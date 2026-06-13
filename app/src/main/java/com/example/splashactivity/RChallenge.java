package com.example.splashactivity;

public class RChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"ら", "り", "る", "れ", "ろ"};
    }

    @Override
    protected String getCategoryName() {
        return "R";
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
            case "ら": playSound(R.raw.ra_hira); break;
            case "り": playSound(R.raw.ri_hira); break;
            case "る": playSound(R.raw.ru_hira); break;
            case "れ": playSound(R.raw.re_hira); break;
            case "ろ": playSound(R.raw.ro_hira); break;
        }
    }
}
