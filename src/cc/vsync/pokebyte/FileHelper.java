package cc.vsync.pokebyte;

import java.awt.Image;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.ImageIcon;

import cc.vsync.pokebyte.pokemon.Pokemon;
import cc.vsync.pokebyte.pokemon.type.Electric;
import cc.vsync.pokebyte.pokemon.type.Fire;
import cc.vsync.pokebyte.pokemon.type.Grass;
import cc.vsync.pokebyte.pokemon.type.Water;

public class FileHelper {
	private static final Path saveFile = Paths.get("save.txt");
	private static final ArrayList<String> sounds = new ArrayList<>();

	public static List<String> getResourceData(String file) {
		ArrayList<String> lines = new ArrayList<>();
		URL resource = FileHelper.class.getResource("/data/" + file);
		if (resource == null) {
			Utility.showError("Neizdevās atrast failu " + file + ".");
			return lines;
		}
		try (Scanner scanner = new Scanner(resource.openStream(), "UTF-8")) {
			while (scanner.hasNextLine()) {
				lines.add(scanner.nextLine());
			}
		} catch (IOException e) {
			Utility.showError("Neizdevās nolasīt failu " + file + ".");
		}
		return lines;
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
				Utility.showError("Nezināms pokemona tips: " + type);
				return new ArrayList<>();
			}
		}
		return pokedex;
	}

	public static ImageIcon getResourceImage(Pokemon pokemon) {
		String name = pokemon.getName().toLowerCase();
		URL resource = FileHelper.class.getResource("/images/" + name + ".png");
		if (resource == null) {
			return null;
		}
		ImageIcon image = new ImageIcon(resource);
		Image scaled = image.getImage().getScaledInstance(128, -1, Image.SCALE_SMOOTH);
		return new ImageIcon(scaled, pokemon.getName());
	}

	private static URL getSound(String name) {
		return FileHelper.class.getResource("/audio/" + name + ".wav");
	}

	public static void playSpecialSound(Pokemon pokemon) {
		String type = pokemon.getClass().getSimpleName().toLowerCase();
		playSound(getSound(type) != null ? type : "special");
	}

	public static synchronized void playSound(String name) {
		sounds.add(name);
		if (sounds.size() == 1) {
			playNextSound();
		}
	}

	public static synchronized void clearPendingSounds() {
		while (sounds.size() > 1) {
			sounds.remove(sounds.size() - 1);
		}
	}

	private static synchronized void finishSound() {
		sounds.remove(0);
		playNextSound();
	}

	private static void playNextSound() {
		while (!sounds.isEmpty()) {
			URL file = getSound(sounds.get(0));
			if (file == null) {
				sounds.remove(0);
				continue;
			}
			Clip clip = null;
			try (AudioInputStream audio = AudioSystem.getAudioInputStream(file)) {
				clip = AudioSystem.getClip();
				clip.open(audio);
				clip.addLineListener(event -> {
					if (event.getType() == LineEvent.Type.STOP) {
						event.getLine().close();
						finishSound();
					}
				});
				clip.start();
				return;
			} catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException e) {
				if (clip != null) {
					clip.close();
				}
				sounds.remove(0);
			}
		}
	}
	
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
			Utility.showError("Neizdevās saglabāt spēli failā save.txt.");
		}
	}

	public static int loadGame(ArrayList<Pokemon> team, ArrayList<Pokemon> pokedex) {
		if (Files.notExists(saveFile)) {
			return 0;
		}

		try {
			List<String> lines = Files.readAllLines(saveFile);
			if (lines.size() < 2) {
				return -1;
			}
			int trophies = Integer.parseInt(lines.get(0));
			if (trophies < 0) {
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
		} catch (IOException | NumberFormatException e) {
			return -1;
		}
	}

	private static Pokemon loadMember(String line, ArrayList<Pokemon> pokedex) {
		String[] data = line.split(",", -1);
		Pokemon species = Pokemon.findByName(pokedex, data[0]);
		if (data.length < 6 || species == null) {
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
		Pokemon pokemon = species.createNew();
		pokemon.setNickname(nickname);
		pokemon.restoreStats(level, health, maxHealth, attackPower);
		return pokemon;
	}
}
