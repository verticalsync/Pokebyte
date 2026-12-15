package cc.vsync.pokebyte.pokemon;

import java.util.List;

public abstract class Pokemon {
	public static final int DODGE_CHANCE = 70;
	public static final int STRONG_BONUS = 15;
	public static final int WEAK_BONUS = 3;
	private final String name;
	private String nickname = "";
	private int maxHealth;
	private int attackPower;
	private final String evolution;
	private final int evolutionLevel;
	private int health;
	private int level = 1;

	protected Pokemon(String name, int maxHealth, int attackPower, String evolution, int evolutionLevel) {
		this.name = name;
		this.maxHealth = maxHealth;
		this.health = maxHealth;
		this.attackPower = attackPower;
		this.evolution = evolution;
		this.evolutionLevel = evolutionLevel;
	}

	public int calculateDamage(int moveDamage) {
		return attackPower + moveDamage;
	}

	public abstract Pokemon createNew();

	public abstract String getSpecialMove();

	public abstract int getSpecialBonus(Pokemon target);

	protected int specialBonus(boolean strong, boolean weak) {
		if (strong) {
			return STRONG_BONUS;
		}
		return weak ? WEAK_BONUS : 10;
	}

	public static Pokemon findByName(List<Pokemon> pokemon, String name) {
		for (Pokemon member : pokemon) {
			if (member.name.equals(name)) {
				return member;
			}
		}
		return null;
	}

	public void attack(Pokemon target, int moveDamage) {
		target.takeDamage(calculateDamage(moveDamage));
	}

	public boolean dodge() {
		return Math.random() * 100 < DODGE_CHANCE;
	}

	public void takeDamage(int amount) {
		health = Math.max(0, health - amount);
	}

	public void heal() {
		health = maxHealth;
	}

	public boolean isAlive() {
		return health > 0;
	}

	public void levelUp() {
		level++;
		attackPower += 2;
		maxHealth += 4;
		health += 4;
	}

	public Pokemon evolve(Pokemon species) {
		if (!canEvolve() || !evolution.equals(species.name)) {
			return this;
		}
		Pokemon evolved = species.createNew();
		evolved.nickname = nickname;
		evolved.level = level;
		return evolved;
	}

	public boolean canEvolve() {
		return !evolution.isEmpty() && level >= evolutionLevel;
	}

	public String getDescription() {
		return String.format("%s (%d. līmenis) | Dzīvības %d/%d | Uzbrukuma spēks %d", getDisplayName(), level, health, maxHealth, attackPower);
	}

	public String getNickname() {
		return nickname;
	}

	public void restoreStats(int level, int health, int maxHealth, int attackPower) {
		this.level = level;
		this.health = health;
		this.maxHealth = maxHealth;
		this.attackPower = attackPower;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public String getDisplayName() {
		return nickname.isEmpty() ? name : nickname + " (" + name + ")";
	}

	public String getName() {
		return name;
	}

	public int getLevel() {
		return level;
	}

	public int getHealth() {
		return health;
	}

	public int getMaxHealth() {
		return maxHealth;
	}

	public int getAttackPower() {
		return attackPower;
	}

	public String getEvolution() {
		return evolution;
	}

	public int getEvolutionLevel() {
		return evolutionLevel;
	}
}
