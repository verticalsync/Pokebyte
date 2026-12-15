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
			String title = tournament ? "Turnīrs   " + round + " / 3" : "Cīņa";
			String lastTurn = fight(player, opponent, title);
			if (lastTurn == null) {
				return false;
			}

			Pokemon winner = gainLevel(player, pokedex);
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
		}
	}

	private static String useMove(Pokemon attacker, Pokemon target, boolean special) {
		String move = special ? attacker.getSpecialMove() : "parasto uzbrukumu";
		String message = attacker.getDisplayName() + " izmantoja " + move;
		if (special && random.nextInt(10) >= 7) {
			return message + ", bet netrāpīja.";
		}
		int bonus = special ? attacker.getSpecialBonus(target) : 5;
		attacker.attack(target, bonus);
		message += ". Nodarītais kaitējums: " + attacker.calculateDamage(bonus) + ".";
		if (bonus == 15) {
			message += " Ļoti efektīvi!";
		} else if (bonus == 3) {
			message += " Ne pārāk efektīvi.";
		}
		return message;
	}

	private static String fight(Pokemon player, Pokemon opponent, String title) {
		String trainer = Utility.getRandomTrainerName();
		boolean potion = true;
		String log = "";
		String attack = "Uzbrukums (" + player.calculateDamage(5) + ")";
		String special = player.getSpecialMove() + " (" + player.calculateDamage(player.getSpecialBonus(opponent)) + ")";
		while (player.isAlive() && opponent.isAlive()) {
			String[] actions = potion ? new String[] {attack, special, "Dziedēt", "Pamest cīņu"}
					: new String[] {attack, special, "Pamest cīņu"};
			JLabel rival = Utility.createPokemonLabel(trainer + "  -  " + opponent.getDescription(), opponent, JLabel.RIGHT);
			JLabel active = Utility.createPokemonLabel("Tu  -  " + player.getDescription(), player, JLabel.LEFT);
			Object[] status = {rival, active, log};
			int choice = Utility.showOptions(title, status, actions);
			if (choice == JOptionPane.CLOSED_OPTION || choice == actions.length - 1) {
				return null;
			}
			if (choice == 2) {
				if (player.getHealth() == player.getMaxHealth()) {
					log = "Dzīvība jau ir pilnībā atjaunota.";
					continue;
				}
				player.heal();
				potion = false;
				log = "Tu atjaunoji pokemona veselību.";
			} else {
				log = "Tu: " + useMove(player, opponent, choice == 1);
			}
			if (opponent.isAlive()) {
				log += "\n" + trainer + ": " + useMove(opponent, player, random.nextBoolean());
			}
		}
		if (!player.isAlive()) {
			Utility.showMessage(log + "\n" + trainer + " uzvarēja! " + player.getDisplayName() + " zaudēja samaņu.");
			return null;
		}
		return log;
	}
}
