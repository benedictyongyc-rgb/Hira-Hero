package com.example.splashactivity;

public class BYChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"びゃ", "びゅ", "びょ"};
    }

    @Override
    protected String getCategoryName() {
        return "BY";
    }

    @Override
    protected int getBackgroundResource() {
        return R.drawable.yoon_castle;
    }

    @Override
    protected int getMonsterDrawable() {
        return R.drawable.golem;
    }

    @Override
    protected void playCharacterSound(String character) {
        switch (character) {
            case "びゃ": playSound(R.raw.bya_hira); break;
            case "びゅ": playSound(R.raw.byu_hira); break;
            case "びょ": playSound(R.raw.byo_hira); break;
        }
    }
}
