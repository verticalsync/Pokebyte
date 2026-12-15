package cc.vsync.pokebyte;

import java.awt.Image;
import java.io.IOException;
import java.nio.file.Files;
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
	
	public static void readFile(String file) {}
	public static void writeFile(String file, String content) {}
}
