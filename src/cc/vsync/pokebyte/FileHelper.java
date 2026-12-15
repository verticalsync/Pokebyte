package cc.vsync.pokebyte;

import java.awt.Image;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;

import cc.vsync.pokebyte.pokemon.Pokemon;
import cc.vsync.pokebyte.pokemon.type.Electric;
import cc.vsync.pokebyte.pokemon.type.Fire;
import cc.vsync.pokebyte.pokemon.type.Grass;
import cc.vsync.pokebyte.pokemon.type.Water;

public class FileHelper {
	private static Path saveFile = Paths.get("save.txt");

	public static List<String> getResourceData(String file) {
		try {
			return Files.readAllLines(Paths.get("resources", "data", file));
		} catch (IOException e) {
			Utility.showError("Could not read " + file + ", " + e.getMessage());
			return new ArrayList<>();
		}
	}

	public static ArrayList<Pokemon> loadPokemon() {
		ArrayList<Pokemon> pokedex = new ArrayList<>();
		for (String line : getResourceData("pokemon.txt")) {
			String[] data = line.split(",");
			String name = data[0];
			String type = data[1];
			int health = Integer.parseInt(data[2]);
			int attackPower = Integer.parseInt(data[3]);
			String evolution = data[4];
			int evolutionLevel = Integer.parseInt(data[5]);

			switch (type) {
			case "Electric":
				pokedex.add(new Electric(name, health, attackPower, evolution, evolutionLevel));
				break;
			case "Water":
				pokedex.add(new Water(name, health, attackPower, evolution, evolutionLevel));
				break;
			case "Fire":
				pokedex.add(new Fire(name, health, attackPower, evolution, evolutionLevel));
				break;
			case "Grass":
				pokedex.add(new Grass(name, health, attackPower, evolution, evolutionLevel));
				break;
			default:
				Utility.showError("Unknown type: " + type);
				return new ArrayList<>();
			}
		}
		return pokedex;
	}

	public static ImageIcon getResourceImage(Pokemon pokemon) {
		String name = pokemon.getName().toLowerCase();
		ImageIcon image = new ImageIcon("resources/images/" + name + ".png");
		Image scaled = image.getImage().getScaledInstance(128, -1, Image.SCALE_SMOOTH);
		return new ImageIcon(scaled, pokemon.getName());
	}

	public static void getResourceSound(String file) {}
	
	public static void saveGame(ArrayList<Pokemon> team, int trophies) {
		ArrayList<String> lines = new ArrayList<>();
		lines.add(String.valueOf(trophies));
		for (Pokemon pokemon : team) {
			lines.add(pokemon.getName() + "," + pokemon.getNickname() + "," + pokemon.getLevel()
					+ "," + pokemon.getHealth() + "," + pokemon.getMaxHealth() + "," + pokemon.getAttackPower());
		}

		try {
			Files.write(saveFile, lines);
		} catch (IOException e) {
			Utility.showError("Could not save your progress. " + e.getMessage());
		}
	}

	public static int loadGame(ArrayList<Pokemon> team, ArrayList<Pokemon> pokedex) {
		if (Files.notExists(saveFile)) {
			return 0;
		}

		try {
			List<String> lines = Files.readAllLines(saveFile);
			int trophies = Integer.parseInt(lines.get(0));
			if (trophies < 0 || lines.size() < 2) {
				return -1;
			}
			ArrayList<Pokemon> savedTeam = new ArrayList<>();
			for (int i = 1; i < lines.size(); i++) {
				Pokemon pokemon = loadMember(lines.get(i), pokedex);
				if (pokemon == null) {
					return -1;
				}
				savedTeam.add(pokemon);
			}
			team.clear();
			team.addAll(savedTeam);
			return trophies;
		} catch (IOException | NumberFormatException | IndexOutOfBoundsException e) {
			return -1;
		}
	}

	private static Pokemon loadMember(String line, ArrayList<Pokemon> pokedex) {
		String[] data = line.split(",", -1);
		if (data.length < 6) {
			return null;
		}
		
		int start = data.length - 4;
		int level = Integer.parseInt(data[start]);
		int health = Integer.parseInt(data[start + 1]);
		int maxHealth = Integer.parseInt(data[start + 2]);
		int attackPower = Integer.parseInt(data[start + 3]);
		if (level < 1 || health < 0 || health > maxHealth || maxHealth < 1 || attackPower < 1) {
			return null;
		}
		String nickname = data[1];
		for (int i = 2; i < start; i++) {
			nickname += "," + data[i];
		}
		for (Pokemon species : pokedex) {
			if (species.getName().equals(data[0])) {
				Pokemon pokemon = species.createNew();
				pokemon.setNickname(nickname);
				pokemon.restoreStats(level, health, maxHealth, attackPower);
				return pokemon;
			}
		}
		return null;
	}
}
