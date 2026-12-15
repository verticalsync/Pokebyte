package cc.vsync.pokebyte;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.UIManager;

import cc.vsync.pokebyte.pokemon.Pokemon;

public class Main {
	public static void main(String[] args) {
		UIManager.put("OptionPane.yesButtonText", "Jā");
		UIManager.put("OptionPane.noButtonText", "Nē");
		UIManager.put("OptionPane.okButtonText", "Labi");
		UIManager.put("OptionPane.cancelButtonText", "Atcelt");

		ArrayList<Pokemon> pokedex = FileHelper.loadPokemon();
		if (pokedex.isEmpty()) {
			return;
		}

		ArrayList<Pokemon> team = new ArrayList<>();
		ArrayList<Pokemon> starters = getStarters(pokedex);
		int trophies = FileHelper.loadGame(team, pokedex);
		if (trophies < 0) {
			Utility.showError("Neizdevās ielādēt failu save.txt.");
			return;
		}
		if (team.isEmpty()) {
			if (!startGame(team, starters)) {
				return;
			}
			FileHelper.saveGame(team, trophies);
		}
		showMenu(team, starters, pokedex, trophies);
	}

	private static void showMenu(ArrayList<Pokemon> team, ArrayList<Pokemon> starters,
			ArrayList<Pokemon> pokedex, int trophies) {
		String[] actions = {"Cīņa", "Turnīrs", "Komanda", "Atdzīvināt komandu", "Jauna spēle", "Iziet"};
		while (true) {
			Pokemon active = team.get(0);
			String status = active.getDescription() + "\nKomandas lielums: " + team.size() + "    Trofejas: " + trophies;
			int choice = Utility.showOptions("Pokebyte", status, actions, active);
			switch (choice) {
			case 0:
			case 1:
				if (!active.isAlive()) {
					Utility.showError("Vispirms atdzīvini komandu vai izvēlies citu pokemonu.");
					continue;
				}
				boolean tournament = choice == 1;
				boolean won = Battle.play(team, starters, pokedex, tournament);
				if (tournament && won) {
					trophies++;
				}
				break;
			case 2:
				chooseActive(team);
				break;
			case 3:
				FileHelper.playSound("heal");
				for (Pokemon pokemon : team) {
					pokemon.heal();
				}
				Utility.showMessage("Visi komandas pokemoni ir pilnībā atdzīvināti.");
				break;
			case 4:
				if (!Utility.confirm("Jauna spēle", "Sākt jaunu spēli? Tu zaudēsi tagadējo komandu un visas trofejas.")
						|| !startGame(team, starters)) {
					continue;
				}
				trophies = 0;
				break;
			default:
				return;
			}
			FileHelper.saveGame(team, trophies);
		}
	}

	private static boolean startGame(ArrayList<Pokemon> team, ArrayList<Pokemon> starters) {
		Pokemon starter = chooseStarter(starters);
		if (starter == null) {
			return false;
		}
		String nickname = JOptionPane.showInputDialog(null,
				"Izvēlies iesauku pokemonam " + starter.getName() + " (nav obligāti)", "Pokebyte", JOptionPane.QUESTION_MESSAGE);
		if (nickname != null) {
			starter.setNickname(nickname.trim());
		}
		team.clear();
		team.add(starter);
		return true;
	}

	private static void chooseActive(ArrayList<Pokemon> team) {
		String[] options = new String[team.size()];
		for (int i = 0; i < team.size(); i++) {
			options[i] = team.get(i).getDescription();
		}
		JComboBox<String> choices = new JComboBox<>(options);
		JLabel preview = Utility.createPokemonLabel("", team.get(0), JLabel.CENTER);
		choices.addActionListener(event -> preview.setIcon(FileHelper.getResourceImage(team.get(choices.getSelectedIndex()))));
		Object[] message = {preview, "Izvēlies pokemonu cīņai", choices};
		if (Utility.confirm("Tava komanda", message)) {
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

		int choice = Utility.showOptions("Izvēlies savu pirmo pokemonu", portraits, options.toArray());
		if (choice == JOptionPane.CLOSED_OPTION) {
			return null;
		}
		return starters.get(choice).createNew();
	}
}
