package com.example.splashactivity;

public class HYChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"ひゃ", "ひゅ", "ひょ"};
    }

    @Override
    protected String getCategoryName() {
        return "HY";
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
            case "ひゃ": playSound(R.raw.hya_hira); break;
            case "ひゅ": playSound(R.raw.hyu_hira); break;
            case "ひょ": playSound(R.raw.hyo_hira); break;
        }
    }
}
