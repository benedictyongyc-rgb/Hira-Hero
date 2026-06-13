package com.example.splashactivity;

public class KChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"か", "き", "く", "け", "こ"};
    }

    @Override
    protected String getCategoryName() {
        return "K";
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
            case "か": playSound(R.raw.ka_hira); break;
            case "き": playSound(R.raw.ki_hira); break;
            case "く": playSound(R.raw.ku_hira); break;
            case "け": playSound(R.raw.ke_hira); break;
            case "こ": playSound(R.raw.ko_hira); break;
        }
    }
}
