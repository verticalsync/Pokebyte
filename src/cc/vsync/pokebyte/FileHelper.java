package cc.vsync.pokebyte;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import cc.vsync.pokebyte.pokemon.Pokemon;
import cc.vsync.pokebyte.pokemon.type.Electric;
import cc.vsync.pokebyte.pokemon.type.Fire;
import cc.vsync.pokebyte.pokemon.type.Grass;
import cc.vsync.pokebyte.pokemon.type.Water;

public class FileHelper {
	private static final HashMap<String, ImageIcon> images = new HashMap<>();

	public static InputStream getResourceData(String file) {
		return FileHelper.class.getResourceAsStream("/data/" + file);
	}

	public static ArrayList<Pokemon> loadPokemon() {
		ArrayList<Pokemon> pokedex = new ArrayList<>();
		InputStream file = getResourceData("pokemon.txt");
		if (file == null) {
			Utility.showError("Could not find data/pokemon.txt");
			return pokedex;
		}

		try (BufferedReader reader = new BufferedReader(new InputStreamReader(file))) {
			String line;
			while ((line = reader.readLine()) != null) {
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
		} catch (IOException e) {
			Utility.showError("Could not read pokemon.txt, " + e.getMessage());
			pokedex.clear();
		}
		return pokedex;
	}

	public static ImageIcon getResourceImage(Pokemon pokemon) {
		String name = pokemon.getName().toLowerCase(Locale.ROOT);
		if (!images.containsKey(name)) {
			try (InputStream file = FileHelper.class.getResourceAsStream("/images/" + name + ".png")) {
				BufferedImage image = file == null ? null : ImageIO.read(file);
				if (image == null) {
					return null;
				}
				Image scaled = image.getScaledInstance(128, -1, Image.SCALE_SMOOTH);
				images.put(name, new ImageIcon(scaled, pokemon.getName()));
			} catch (IOException e) {
				return null;
			}
		}
		return images.get(name);
	}

	public static void getResourceSound(String file) {}
	
	public static void readFile(String file) {}
	public static void writeFile(String file, String content) {}
}
