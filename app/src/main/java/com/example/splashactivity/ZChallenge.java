package com.example.splashactivity;

public class ZChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"ざ", "じ", "ず", "ぜ", "ぞ"};
    }

    @Override
    protected String getCategoryName() {
        return "Z";
    }

    @Override
    protected int getBackgroundResource() {
        return R.drawable.dakuon_castle;
    }

    @Override
    protected int getMonsterDrawable() {
        return R.drawable.red_dragon;
    }

    @Override
    protected void playCharacterSound(String character) {
        switch (character) {
            case "ざ": playSound(R.raw.za_hira); break;
            case "じ": playSound(R.raw.ji_hira); break;
            case "ず": playSound(R.raw.zu_hira); break;
            case "ぜ": playSound(R.raw.ze_hira); break;
            case "ぞ": playSound(R.raw.zo_hira); break;
        }
    }
}
