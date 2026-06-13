package com.example.splashactivity;

public class CHChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"ちゃ", "ちゅ", "ちょ"};
    }

    @Override
    protected String getCategoryName() {
        return "CH";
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
            case "ちゃ": playSound(R.raw.cha_hira); break;
            case "ちゅ": playSound(R.raw.chu_hira); break;
            case "ちょ": playSound(R.raw.cho_hira); break;
        }
    }
}
