package cc.vsync.pokebyte;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import cc.vsync.pokebyte.pokemon.Pokemon;

public class Main {
	public static void main(String[] args) {
		ArrayList<Pokemon> pokedex = FileHelper.loadPokemon();
		if (pokedex.isEmpty()) {
			return;
		}

		ArrayList<Pokemon> team = new ArrayList<>();
		ArrayList<Pokemon> starters = getStarters(pokedex);
		Pokemon starter = chooseStarter(starters);
		if (starter == null) {
			return;
		}

		String nickname = JOptionPane.showInputDialog(null,
				"Give " + starter.getName() + " a nickname (optional):", "Pokebyte", JOptionPane.QUESTION_MESSAGE);
		if (nickname != null) {
			starter.setNickname(nickname.trim());
		}
		team.add(starter);
		String[] actions = {"Battle", "Tournament", "Team", "Heal team", "Exit"};
		int trophies = 0;
		while (true) {
			String status = team.get(0).getDescription() + "\nTeam size: " + team.size() + "    Trophies: " + trophies;
			int choice = Utility.showOptions("Pokebyte", status, actions, team.get(0));
			switch (choice) {
			case 0:
			case 1:
				if (!team.get(0).isAlive()) {
					Utility.showError("Heal your team or choose another Pokémon first.");
				} else if (Battle.play(team, starters, pokedex, choice == 1) && choice == 1) {
					trophies++;
				}
				break;
			case 2:
				chooseActive(team);
				break;
			case 3:
				for (Pokemon pokemon : team) {
					pokemon.heal();
				}
				Utility.showMessage("Your team is back at full health.");
				break;
			default:
				return;
			}
		}
	}

	private static void chooseActive(ArrayList<Pokemon> team) {
		String[] options = new String[team.size()];
		for (int i = 0; i < team.size(); i++) {
			options[i] = team.get(i).getDescription();
		}
		JComboBox<String> choices = new JComboBox<>(options);
		JLabel preview = Utility.createPokemonLabel("", team.get(0), JLabel.CENTER);
		choices.addActionListener(_ -> preview.setIcon(FileHelper.getResourceImage(team.get(choices.getSelectedIndex()))));
		Object[] message = {preview, "Choose your active Pokémon", choices};
		if (Utility.confirm("Your team", message)) {
			Collections.swap(team, 0, choices.getSelectedIndex());
		}
	}

	static ArrayList<Pokemon> getStarters(ArrayList<Pokemon> pokedex) {
		ArrayList<String> evolutions = new ArrayList<>();
		for (Pokemon pokemon : pokedex) {
			evolutions.add(pokemon.getEvolution());
		}

		ArrayList<Pokemon> starters = new ArrayList<>();
		for (Pokemon pokemon : pokedex) {
			if (!evolutions.contains(pokemon.getName())) {
				starters.add(pokemon);
			}
		}
		return starters;
	}

	private static Pokemon chooseStarter(ArrayList<Pokemon> starters) {
		ArrayList<String> options = new ArrayList<>();
		JPanel portraits = new JPanel(new GridLayout(1, 0, 12, 0));
		for (Pokemon pokemon : starters) {
			options.add(pokemon.getName());
			portraits.add(Utility.createPokemonLabel(pokemon.getName(), pokemon, JLabel.CENTER));
		}

		int choice = Utility.showOptions("Choose your starter", portraits, options.toArray());
		if (choice == JOptionPane.CLOSED_OPTION) {
			return null;
		}
		return starters.get(choice).createNew();
	}
}
