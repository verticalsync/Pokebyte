package cc.vsync.pokebyte;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

import javax.swing.JOptionPane;

public class Utility {
	public static void showError(String message) {
		JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
	}

	private static final Random random = new Random();
	private static final ArrayList<String> trainers = new ArrayList<>();

	public static String getRandomTrainerName() {
		if (trainers.isEmpty()) {
			InputStream file = FileHelper.getResourceData("trainers.txt");
			if (file == null) {
				return "Trainer";
			}
			try (Scanner scanner = new Scanner(file, "UTF-8")) {
				while (scanner.hasNextLine()) {
					trainers.add(scanner.nextLine());
				}
			}
		}
		return trainers.isEmpty() ? "Trainer" : trainers.get(random.nextInt(trainers.size()));
	}
}
