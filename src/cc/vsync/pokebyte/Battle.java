package cc.vsync.pokebyte;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import cc.vsync.pokebyte.pokemon.Pokemon;

public class Battle {
	private static final int SPECIAL_ACCURACY = 70;
	private static final int NORMAL_BONUS = 5;
	private static Random random = new Random();

	static Pokemon gainLevel(Pokemon pokemon, ArrayList<Pokemon> pokedex) {
		pokemon.levelUp();
		if (pokemon.canEvolve()) {
			Pokemon evolution = Pokemon.findByName(pokedex, pokemon.getEvolution());
			if (evolution != null) {
				return pokemon.evolve(evolution);
			}
		}
		return pokemon;
	}

	public static boolean play(ArrayList<Pokemon> team, ArrayList<Pokemon> starters,
			ArrayList<Pokemon> pokedex, boolean tournament) {
		ArrayList<Pokemon> opponents = new ArrayList<>(starters);
		Collections.shuffle(opponents);
		int rounds = tournament ? 3 : 1;
		Pokemon player = team.get(0);

		for (int round = 1; round <= rounds; round++) {
			Pokemon opponent = opponents.get(round - 1).createNew();
			while (opponent.getLevel() < player.getLevel()) {
				opponent = gainLevel(opponent, pokedex);
			}
			String title = tournament ? "Turnīrs   " + round + " / " + rounds : "Cīņa";
			String lastTurn = fight(player, opponent, title);
			if (lastTurn == null) {
				return false;
			}

			Pokemon winner = gainLevel(player, pokedex);
			FileHelper.playSound(tournament && round == rounds ? "tournament" : "victory");
			FileHelper.playSound(winner != player ? "evolution" : "levelup");
			String result = lastTurn + "\nUzvara! ";
			if (winner != player) {
				result += player.getName() + " attīstījās par " + winner.getName() + "!\n";
			}
			player = winner;
			team.set(0, player);
			if (tournament && round < rounds) {
				player.heal();
				result += "DzĪvība atjaunota nākamajai kārtai.\n";
			} else if (tournament) {
				result += "Tu uzvarēji turnīrā!\n";
			}
			Utility.showMessage(title, result + player.getDescription(), player);
			if (!tournament) {
				recruit(team, opponent);
			}
		}
		return true;
	}

	private static void recruit(ArrayList<Pokemon> team, Pokemon opponent) {
		if (Pokemon.findByName(team, opponent.getName()) != null) {
			return;
		}
		if (Utility.confirm("Komandas papildināšana", "Pievienot " + opponent.getName() + " savai komandai?", opponent)) {
			opponent.heal();
			team.add(opponent);
			FileHelper.playSound("recruit");
		}
	}

	private static String useMove(Pokemon attacker, Pokemon target, boolean special, int dodgeBonus) {
		String move = special ? attacker.getSpecialMove() : "Uzbrukums";
		if (special && random.nextInt(100) >= SPECIAL_ACCURACY) {
			FileHelper.playSound("miss");
			return move + " - Netrāpīja!";
		}
		if (special) {
			FileHelper.playSpecialSound(attacker);
		} else {
			FileHelper.playSound("attack");
		}
		int bonus = special ? attacker.getSpecialBonus(target) : NORMAL_BONUS;
		int healthBefore = target.getHealth();
		attacker.attack(target, bonus + dodgeBonus);
		int damage = healthBefore - target.getHealth();
		String message = move + " - Kaitējums: " + damage;
		if (bonus == Pokemon.STRONG_BONUS) {
			message += " - Ļoti efektīvi!";
		} else if (bonus == Pokemon.WEAK_BONUS) {
			message += " - Ne pārāk efektīvi";
		} else if (special) {
			message += " - Parasta efektivitāte";
		}
		return message;
	}

	private static JPanel createFighterPanel(String trainer, Pokemon pokemon, JLabel health, JLabel message) {
		int alignment = message.getHorizontalAlignment();
		JLabel name = new JLabel(pokemon.getDisplayName(), alignment);
		name.putClientProperty("html.disable", true);
		name.setFont(name.getFont().deriveFont(Font.BOLD, 16f));
		health.setHorizontalAlignment(alignment);

		JPanel stats = new JPanel(new GridLayout(5, 1, 0, 2));
		stats.add(new JLabel(trainer, alignment));
		stats.add(name);
		stats.add(new JLabel("Līmenis: " + pokemon.getLevel(), alignment));
		stats.add(health);
		stats.add(new JLabel("Uzbrukuma spēks: " + pokemon.getAttackPower(), alignment));

		JPanel panel = new JPanel(new BorderLayout(20, 0));
		String side = alignment == JLabel.RIGHT ? BorderLayout.EAST : BorderLayout.WEST;
		panel.add(Utility.createPokemonLabel("", pokemon, alignment), side);
		panel.add(stats, BorderLayout.CENTER);
		panel.add(message, BorderLayout.SOUTH);
		return panel;
	}

	private static String healthText(Pokemon pokemon) {
		return "Dzīvības: " + pokemon.getHealth() + "/" + pokemon.getMaxHealth();
	}

	private static String[] getActions(Pokemon player, Pokemon opponent, int dodgeBonus, boolean potion) {
		int normalDamage = player.calculateDamage(NORMAL_BONUS + dodgeBonus);
		int specialDamage = player.calculateDamage(player.getSpecialBonus(opponent) + dodgeBonus);
		String attack = "Uzbrukums (" + normalDamage + " - 100%)";
		String special = player.getSpecialMove() + " (" + specialDamage + " - " + SPECIAL_ACCURACY + "%)";
		String dodge = "Izvairīties (" + Pokemon.DODGE_CHANCE + "%)";
		if (potion) {
			return new String[] {attack, special, dodge, "Dziedēt", "Pamest cīņu"};
		}
		return new String[] {attack, special, dodge, "Pamest cīņu"};
	}

	private static String fight(Pokemon player, Pokemon opponent, String title) {
		String trainer = Utility.getRandomTrainerName();
		boolean potion = true;
		JLabel playerMessage = new JLabel(" ", JLabel.LEFT);
		JLabel opponentMessage = new JLabel(" ", JLabel.RIGHT);
		int dodgeBonus = 0;
		JPanel arena = new JPanel(new BorderLayout(0, 12));
		JLabel opponentHealth = new JLabel();
		JLabel playerHealth = new JLabel();
		arena.add(createFighterPanel(trainer, opponent, opponentHealth, opponentMessage), BorderLayout.NORTH);
		arena.add(createFighterPanel("Tu", player, playerHealth, playerMessage), BorderLayout.SOUTH);

		while (player.isAlive() && opponent.isAlive()) {
			String[] actions = getActions(player, opponent, dodgeBonus, potion);
			opponentHealth.setText(healthText(opponent));
			playerHealth.setText(healthText(player));
			int choice = Utility.showOptions(title, arena, actions);
			FileHelper.clearPendingSounds();
			if (choice == JOptionPane.CLOSED_OPTION || choice == actions.length - 1) {
				return null;
			}
			opponentMessage.setText(" ");
			if (choice == 2) {
				if (player.dodge()) {
					FileHelper.playSound("dodge");
					dodgeBonus = 5;
					playerMessage.setText("Izdevās izvairīties! Nākamajam uzbrukumam +5.");
					continue;
				}
				playerMessage.setText("Neizdevās izvairīties.");
			} else if (choice == 3) {
				if (player.getHealth() == player.getMaxHealth()) {
					playerMessage.setText("Dzīvība jau ir pilnībā atjaunota.");
					continue;
				}
				player.heal();
				potion = false;
				FileHelper.playSound("heal");
				playerMessage.setText("Tu atjaunoji pokemona veselību.");
			} else {
				playerMessage.setText(useMove(player, opponent, choice == 1, dodgeBonus));
				dodgeBonus = 0;
			}
			if (opponent.isAlive()) {
				opponentMessage.setText(useMove(opponent, player, random.nextBoolean(), 0));
			}
		}
		if (!player.isAlive()) {
			FileHelper.playSound("defeat");
			Utility.showMessage(playerMessage.getText() + "\n" + trainer + ": " + opponentMessage.getText()
					+ "\n" + trainer + " uzvarēja! " + player.getDisplayName() + " zaudēja samaņu.");
			return null;
		}
		return playerMessage.getText();
	}
}
