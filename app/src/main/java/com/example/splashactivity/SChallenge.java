package com.example.splashactivity;

public class SChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"さ", "し", "す", "せ", "そ"};
    }

    @Override
    protected String getCategoryName() {
        return "S";
    }

    @Override
    protected int getBackgroundResource() {
        return R.drawable.seion_castle;
    }

    @Override
    protected int getMonsterDrawable() {
        return R.drawable.goblin;
    }

    @Override
    protected void playCharacterSound(String character) {
        switch (character) {
            case "さ": playSound(R.raw.sa_hira); break;
            case "し": playSound(R.raw.shi_hira); break;
            case "す": playSound(R.raw.su_hira); break;
            case "せ": playSound(R.raw.se_hira); break;
            case "そ": playSound(R.raw.so_hira); break;
        }
    }
}
