package cc.vsync.pokebyte;

import java.util.ArrayList;
import java.util.Random;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

import cc.vsync.pokebyte.pokemon.Pokemon;

public class Utility {
	private static Random random = new Random();
	private static ArrayList<String> trainers = new ArrayList<>();

	public static int showOptions(String title, Object message, Object[] options) {
		return showOptions(title, message, options, null);
	}

	public static int showOptions(String title, Object message, Object[] options, Pokemon pokemon) {
		return JOptionPane.showOptionDialog(null, message, title, JOptionPane.DEFAULT_OPTION,
				JOptionPane.PLAIN_MESSAGE, pokemon == null ? null : FileHelper.getResourceImage(pokemon), options, null);
	}

	public static void showMessage(String message) {
		JOptionPane.showMessageDialog(null, message, "Paziņojums", JOptionPane.INFORMATION_MESSAGE);
	}

	public static void showMessage(String title, String message, Pokemon pokemon) {
		JOptionPane.showMessageDialog(null, message, title, JOptionPane.PLAIN_MESSAGE, FileHelper.getResourceImage(pokemon));
	}

	public static boolean confirm(String title, Object message) {
		return JOptionPane.showConfirmDialog(null, message, title, JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
	}

	public static boolean confirm(String title, String message, Pokemon pokemon) {
		return JOptionPane.showConfirmDialog(null, message, title, JOptionPane.YES_NO_OPTION,
				JOptionPane.PLAIN_MESSAGE, FileHelper.getResourceImage(pokemon)) == JOptionPane.YES_OPTION;
	}

	public static JLabel createPokemonLabel(String text, Pokemon pokemon, int alignment) {
		JLabel label = new JLabel(text, FileHelper.getResourceImage(pokemon), alignment);
		if (alignment == JLabel.RIGHT) {
			label.setHorizontalTextPosition(JLabel.LEFT);
		} else if (alignment == JLabel.CENTER) {
			label.setHorizontalTextPosition(JLabel.CENTER);
			label.setVerticalTextPosition(JLabel.BOTTOM);
		}
		return label;
	}

	public static void showError(String message) {
		JOptionPane.showMessageDialog(null, message, "Kļūda", JOptionPane.ERROR_MESSAGE);
	}

	public static String getRandomTrainerName() {
		if (trainers.isEmpty()) {
			trainers.addAll(FileHelper.getResourceData("trainers.txt"));
		}
		return trainers.isEmpty() ? "Treneris" : trainers.get(random.nextInt(trainers.size()));
	}
}
