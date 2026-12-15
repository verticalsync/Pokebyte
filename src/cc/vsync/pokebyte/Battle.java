package cc.vsync.pokebyte;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

import cc.vsync.pokebyte.pokemon.Pokemon;

public class Battle {
	private static final Random random = new Random();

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
			String title = tournament ? "Tournament   " + round + " / 3" : "Battle";
			if (!fight(player, opponent, title)) {
				return false;
			}

			Pokemon winner = gainLevel(player, pokedex);
			String result = "Victory! ";
			if (winner != player) {
				result += player.getName() + " evolved into " + winner.getName() + "!\n";
			}
			player = winner;
			team.set(0, player);
			if (tournament && round < rounds) {
				player.heal();
				result += "Healed for the next round.\n";
			} else if (tournament) {
				result += "You won the tournament!\n";
			}
			JOptionPane.showMessageDialog(null, result + player.getDescription(), title,
					JOptionPane.PLAIN_MESSAGE, FileHelper.getResourceImage(player));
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
		int choice = JOptionPane.showConfirmDialog(null, "Invite " + opponent.getName() + " to your team?",
				"Recruit", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE, FileHelper.getResourceImage(opponent));
		if (choice == JOptionPane.YES_OPTION) {
			opponent.heal();
			team.add(opponent);
		}
	}

	private static boolean fight(Pokemon player, Pokemon opponent, String title) {
		String trainer = Utility.getRandomTrainerName();
		boolean potion = true;
		String log = "Heavy attacks have a 70% chance to hit. You have one full heal.";
		while (player.isAlive() && opponent.isAlive()) {
			String attack = "Attack (" + player.calculateDamage(5) + ")";
			String heavy = "Heavy (" + player.calculateDamage(15) + ")";
			String[] actions = potion ? new String[] {attack, heavy, "Heal", "Leave"}
					: new String[] {attack, heavy, "Leave"};
			JLabel rival = new JLabel(trainer + "  •  " + opponent.getDescription(),
					FileHelper.getResourceImage(opponent), JLabel.RIGHT);
			rival.setHorizontalTextPosition(JLabel.LEFT);
			JLabel active = new JLabel("You  •  " + player.getDescription(),
					FileHelper.getResourceImage(player), JLabel.LEFT);
			Object[] status = {rival, active, log};
			int choice = JOptionPane.showOptionDialog(null, status, title, JOptionPane.DEFAULT_OPTION,
					JOptionPane.PLAIN_MESSAGE, null, actions, null);
			if (choice == JOptionPane.CLOSED_OPTION || choice == actions.length - 1) {
				return false;
			}
			if (choice == 2) {
				if (player.getHealth() == player.getMaxHealth()) {
					log = "You're already at full health.";
					continue;
				}
				player.heal();
				potion = false;
				log = "You healed.";
			} else if (choice == 1 && random.nextInt(10) >= 7) {
				log = "You missed.";
			} else {
				int bonus = choice == 0 ? 5 : 15;
				player.attack(opponent, bonus);
				log = "You dealt " + player.calculateDamage(bonus) + " damage.";
			}
			if (opponent.isAlive()) {
				int bonus = random.nextBoolean() ? 0 : 5;
				opponent.attack(player, bonus);
				log += " " + trainer + " dealt " + opponent.calculateDamage(bonus) + " damage.";
			}
		}
		if (!player.isAlive()) {
			JOptionPane.showMessageDialog(null, trainer + " won! " + player.getDisplayName() + " fainted.");
		}
		return player.isAlive();
	}
}
