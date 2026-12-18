package dev.projecteclipse.core.data;

public final class PlayerProfile {
    private int level;
    private long experience;

    public PlayerProfile(int level, long experience) {
        this.level = Math.max(1, level);
        this.experience = Math.max(0, experience);
    }

    public int getLevel() {
        return level;
    }

    public long getExperience() {
        return experience;
    }

    public void addExperience(long amount, int baseXp, int xpPerLevel) {
        if (amount <= 0) return;
        experience = Math.addExact(experience, amount);

        while (experience >= xpToNextLevel(baseXp, xpPerLevel)) {
            experience -= xpToNextLevel(baseXp, xpPerLevel);
            level++;
        }
    }

    public long xpToNextLevel(int baseXp, int xpPerLevel) {
        return Math.max(1L, (long) baseXp + (long) (level - 1) * xpPerLevel);
    }
}
