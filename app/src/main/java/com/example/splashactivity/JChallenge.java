package com.example.splashactivity;

public class JChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"じゃ", "じゅ", "じょ"};
    }

    @Override
    protected String getCategoryName() {
        return "J";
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
            case "じゃ": playSound(R.raw.ja_hira); break;
            case "じゅ": playSound(R.raw.ju_hira); break;
            case "じょ": playSound(R.raw.jo_hira); break;
        }
    }
}
