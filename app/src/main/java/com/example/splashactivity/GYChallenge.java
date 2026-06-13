package com.example.splashactivity;

public class GYChallenge extends BaseChallengeActivity {
    @Override
    protected String[] getCharacters() {
        return new String[]{"ぎゃ", "ぎゅ", "ぎょ"};
    }

    @Override
    protected String getCategoryName() {
        return "GY";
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
            case "ぎゃ": playSound(R.raw.gya_hira); break;
            case "ぎゅ": playSound(R.raw.gyu_hira); break;
            case "ぎょ": playSound(R.raw.gyo_hira); break;
        }
    }
}
