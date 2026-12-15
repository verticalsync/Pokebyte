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
			int choice = JOptionPane.showOptionDialog(null, team.get(0).getDescription()
					+ "\nTeam size: " + team.size() + "    Trophies: " + trophies,
					"Pokebyte", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
					FileHelper.getResourceImage(team.get(0)), actions, null);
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
				JOptionPane.showMessageDialog(null, "Your team is back at full health.");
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
		JLabel preview = new JLabel(FileHelper.getResourceImage(team.get(0)), JLabel.CENTER);
		choices.addActionListener(event -> preview.setIcon(FileHelper.getResourceImage(team.get(choices.getSelectedIndex()))));
		Object[] message = {preview, "Choose your active Pokémon", choices};
		int choice = JOptionPane.showConfirmDialog(null, message, "Your team",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (choice == JOptionPane.OK_OPTION) {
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
			JLabel portrait = new JLabel(pokemon.getName(), FileHelper.getResourceImage(pokemon), JLabel.CENTER);
			portrait.setHorizontalTextPosition(JLabel.CENTER);
			portrait.setVerticalTextPosition(JLabel.BOTTOM);
			portraits.add(portrait);
		}

		int choice = JOptionPane.showOptionDialog(null, portraits, "Choose your starter",
				JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options.toArray(), null);
		if (choice == JOptionPane.CLOSED_OPTION) {
			return null;
		}
		return starters.get(choice).createNew();
	}
}
