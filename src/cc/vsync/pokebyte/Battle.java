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
	private static Random random = new Random();

	static Pokemon gainLevel(Pokemon pokemon, ArrayList<Pokemon> pokedex) {
		pokemon.levelUp();
		if (pokemon.canEvolve()) {
			for (Pokemon species : pokedex) {
				if (species.getName().equals(pokemon.getEvolution())) {
					return pokemon.evolve(species);
				}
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
			String title = tournament ? "Turnīrs   " + round + " / 3" : "Cīņa";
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
		for (Pokemon member : team) {
			if (member.getName().equals(opponent.getName())) {
				return;
			}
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
		int bonus = special ? attacker.getSpecialBonus(target) : 5;
		int healthBefore = target.getHealth();
		attacker.attack(target, bonus + dodgeBonus);
		int damage = healthBefore - target.getHealth();
		String message = move + " - Kaitējums: " + damage;
		if (bonus == 15) {
			message += " - Ļoti efektīvi!";
		} else if (bonus == 3) {
			message += " - Ne pārāk efektīvi";
		} else if (special) {
			message += " - Parasta efektivitāte";
		}
		return message;
	}

	private static JPanel createFighterPanel(String trainer, Pokemon pokemon, JLabel health, int alignment) {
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
		return panel;
	}

	private static String healthText(Pokemon pokemon) {
		return "Dzīvības: " + pokemon.getHealth() + "/" + pokemon.getMaxHealth();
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
		JPanel rival = createFighterPanel(trainer, opponent, opponentHealth, JLabel.RIGHT);
		JPanel active = createFighterPanel("Tu", player, playerHealth, JLabel.LEFT);
		rival.add(opponentMessage, BorderLayout.SOUTH);
		active.add(playerMessage, BorderLayout.SOUTH);
		arena.add(rival, BorderLayout.NORTH);
		arena.add(active, BorderLayout.SOUTH);

		while (player.isAlive() && opponent.isAlive()) {
			String attack = "Uzbrukums (" + player.calculateDamage(5 + dodgeBonus) + " - 100%)";
			int damage = player.calculateDamage(player.getSpecialBonus(opponent) + dodgeBonus);
			String special = player.getSpecialMove() + " (" + damage + " - " + SPECIAL_ACCURACY + "%)";
			String dodge = "Izvairīties (" + Pokemon.DODGE_CHANCE + "%)";
			String[] actions = potion ? new String[] {attack, special, dodge, "Dziedēt", "Pamest cīņu"}
					: new String[] {attack, special, dodge, "Pamest cīņu"};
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
