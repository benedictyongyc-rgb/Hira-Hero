package com.example.splashactivity;

public class KYChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"きゃ", "きゅ", "きょ"};
    }

    @Override
    protected String getCategoryName() {
        return "KY";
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
            case "きゃ": playSound(R.raw.kya_hira); break;
            case "きゅ": playSound(R.raw.kyu_hira); break;
            case "きょ": playSound(R.raw.kyo_hira); break;
        }
    }
}
