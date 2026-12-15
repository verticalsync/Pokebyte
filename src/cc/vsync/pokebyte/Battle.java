package cc.vsync.pokebyte;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

import cc.vsync.pokebyte.pokemon.Pokemon;

public class Battle {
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
			String title = tournament ? "Tournament   " + round + " / 3" : "Battle";
			String lastTurn = fight(player, opponent, title);
			if (lastTurn == null) {
				return false;
			}

			Pokemon winner = gainLevel(player, pokedex);
			String result = lastTurn + "\nVictory! ";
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
		if (Utility.confirm("Recruit", "Invite " + opponent.getName() + " to your team?", opponent)) {
			opponent.heal();
			team.add(opponent);
		}
	}

	private static String useMove(Pokemon attacker, Pokemon target, boolean special) {
		String move = special ? attacker.getSpecialMove() : "Attack";
		String message = attacker.getDisplayName() + " used " + move;
		if (special && random.nextInt(10) >= 7) {
			return message + " and missed.";
		}
		int bonus = special ? attacker.getSpecialBonus(target) : 5;
		attacker.attack(target, bonus);
		message += " for " + attacker.calculateDamage(bonus) + " damage.";
		if (bonus == 15) {
			message += " Super effective!";
		} else if (bonus == 3) {
			message += " Not very effective.";
		}
		return message;
	}

	private static String fight(Pokemon player, Pokemon opponent, String title) {
		String trainer = Utility.getRandomTrainerName();
		boolean potion = true;
		String log = "Special moves have a 70% chance to hit. You have one full heal.";
		String attack = "Attack (" + player.calculateDamage(5) + ")";
		String special = player.getSpecialMove() + " (" + player.calculateDamage(player.getSpecialBonus(opponent)) + ")";
		while (player.isAlive() && opponent.isAlive()) {
			String[] actions = potion ? new String[] {attack, special, "Heal", "Leave"}
					: new String[] {attack, special, "Leave"};
			JLabel rival = Utility.createPokemonLabel(trainer + "  •  " + opponent.getDescription(), opponent, JLabel.RIGHT);
			JLabel active = Utility.createPokemonLabel("You  •  " + player.getDescription(), player, JLabel.LEFT);
			Object[] status = {rival, active, log};
			int choice = Utility.showOptions(title, status, actions);
			if (choice == JOptionPane.CLOSED_OPTION || choice == actions.length - 1) {
				return null;
			}
			if (choice == 2) {
				if (player.getHealth() == player.getMaxHealth()) {
					log = "You're already at full health.";
					continue;
				}
				player.heal();
				potion = false;
				log = "You healed.";
			} else {
				log = "You: " + useMove(player, opponent, choice == 1);
			}
			if (opponent.isAlive()) {
				log += "\n" + trainer + ": " + useMove(opponent, player, random.nextBoolean());
			}
		}
		if (!player.isAlive()) {
			Utility.showMessage(log + "\n" + trainer + " won! " + player.getDisplayName() + " fainted.");
			return null;
		}
		return log;
	}
}
