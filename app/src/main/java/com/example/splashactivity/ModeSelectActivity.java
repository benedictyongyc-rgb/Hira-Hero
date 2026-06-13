package com.example.splashactivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import java.util.ArrayList;
import java.util.List;

public class ModeSelectActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private ImageView iconTutorial, iconModeSelect, iconLeaderboard;
    private TextView txtUsername, txtTotalScore, txtTotalKills;
    private DatabaseHelper dbHelper;

    private MediaPlayer mediaPlayer;
    private final int[] playlist = {R.raw.lobby_music_loop, R.raw.bass_echo, R.raw.piano_echo, R.raw.short_piano_background, R.raw.happy_relaxing_loop};
    private int currentTrackIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mode_select);

        dbHelper = new DatabaseHelper(this);
        viewPager = findViewById(R.id.viewPager);
        iconTutorial = findViewById(R.id.iconTutorial);
        iconModeSelect = findViewById(R.id.iconModeSelect);
        iconLeaderboard = findViewById(R.id.iconLeaderboard);
        
        txtUsername = findViewById(R.id.txtUsername);
        txtTotalScore = findViewById(R.id.txtTotalScore);
        txtTotalKills = findViewById(R.id.txtTotalKills);

        loadUserData();
        playPlaylist();

        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                switch (position) {
                    case 0: return new TutorialFragment();
                    case 2: return new LeaderboardFragment();
                    default: return new ModeListFragment();
                }
            }

            @Override
            public int getItemCount() {
                return 3;
            }

            @Override
            public long getItemId(int position) {
                // Ensure fresh fragments on data set change
                return (long) getSharedPreferences("GameScores", MODE_PRIVATE).getString("current_username", "User").hashCode() + position;
            }

            @Override
            public boolean containsItem(long itemId) {
                return true;
            }
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateNavIcons(position);
            }
        });

        findViewById(R.id.navTutorial).setOnClickListener(v -> viewPager.setCurrentItem(0));
        findViewById(R.id.navModeSelect).setOnClickListener(v -> viewPager.setCurrentItem(1));
        findViewById(R.id.navLeaderboard).setOnClickListener(v -> viewPager.setCurrentItem(2));

        viewPager.setCurrentItem(1, false);
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("GameScores", MODE_PRIVATE);
        String username = prefs.getString("current_username", "User");
        txtUsername.setText(username);

        Cursor cursor = dbHelper.getUserData(username);
        if (cursor != null && cursor.moveToFirst()) {
            int scoreIdx = cursor.getColumnIndex(DatabaseHelper.COL_3);
            int killsIdx = cursor.getColumnIndex(DatabaseHelper.COL_4);
            if (scoreIdx != -1) txtTotalScore.setText(String.valueOf(cursor.getInt(scoreIdx)));
            if (killsIdx != -1) txtTotalKills.setText(String.valueOf(cursor.getInt(killsIdx)));
            cursor.close();
        }
    }

    private void updateNavIcons(int position) {
        float activeScale = 1.2f;
        float inactiveScale = 1.0f;
        iconTutorial.setScaleX(position == 0 ? activeScale : inactiveScale);
        iconTutorial.setScaleY(position == 0 ? activeScale : inactiveScale);
        iconModeSelect.setScaleX(position == 1 ? activeScale : inactiveScale);
        iconModeSelect.setScaleY(position == 1 ? activeScale : inactiveScale);
        iconLeaderboard.setScaleX(position == 2 ? activeScale : inactiveScale);
        iconLeaderboard.setScaleY(position == 2 ? activeScale : inactiveScale);
    }

    private void playPlaylist() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = MediaPlayer.create(this, playlist[currentTrackIndex]);
        if (mediaPlayer != null) {
            mediaPlayer.start();
            mediaPlayer.setOnCompletionListener(mp -> {
                currentTrackIndex = (currentTrackIndex + 1) % playlist.length;
                playPlaylist();
            });
        }
    }

    public void stopMusic() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mediaPlayer != null) {
            mediaPlayer.start();
        } else {
            playPlaylist();
        }
        loadUserData();
        
        // Force refresh the ViewPager to ensure fragments pick up the current user's progress
        if (viewPager != null && viewPager.getAdapter() != null) {
            viewPager.setAdapter(viewPager.getAdapter());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopMusic();
    }

    // --- Fragments ---

    public static class TutorialFragment extends Fragment {
        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            return inflater.inflate(R.layout.fragment_tutorial, container, false);
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            // Start GIF animations if they are animatable
            startGifAnimation(view.findViewById(R.id.gifSeion));
            startGifAnimation(view.findViewById(R.id.gifDakuon));
            startGifAnimation(view.findViewById(R.id.gifYoon));
        }

        private void startGifAnimation(ImageView imageView) {
            if (imageView == null) return;
            Drawable drawable = imageView.getDrawable();
            if (drawable instanceof Animatable) {
                ((Animatable) drawable).start();
            }
        }
    }

    public static class ModeListFragment extends Fragment {
        private ScoreManager scoreManager;
        private Animation slideInRight;
        private Animation slideOutLeft;
        private Animation slideDown;

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            return inflater.inflate(R.layout.fragment_mode_list, container, false);
        }

        @Override
        public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            scoreManager = new ScoreManager(requireContext());

            slideDown = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_down);
            slideInRight = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_in_right);
            slideOutLeft = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_out_left);

            initializeModeButtons(view);
        }

        private void initializeModeButtons(View view) {
            setupDifficultyButton(view, R.id.btnSeion, R.id.layoutSeionCategories, R.id.descLayoutSeion);
            setupDifficultyButton(view, R.id.btnDakuon, R.id.layoutDakuonCategories, R.id.descLayoutDakuon);
            setupDifficultyButton(view, R.id.btnHandakuon, R.id.layoutHandakuonCategories, R.id.descLayoutHandakuon);
            setupDifficultyButton(view, R.id.btnYoon, R.id.layoutYoonCategories, R.id.descLayoutYoon);

            // Seion
            setupCategoryButton(view, R.id.btnA, R.id.descLayoutA, R.id.btnStartA, "A");
            setupCategoryButton(view, R.id.btnK, R.id.descLayoutK, R.id.btnStartK, "K");
            setupCategoryButton(view, R.id.btnS, R.id.descLayoutS, R.id.btnStartS, "S");
            setupCategoryButton(view, R.id.btnT, R.id.descLayoutT, R.id.btnStartT, "T");
            setupCategoryButton(view, R.id.btnN, R.id.descLayoutN, R.id.btnStartN, "N");
            setupCategoryButton(view, R.id.btnH, R.id.descLayoutH, R.id.btnStartH, "H");
            setupCategoryButton(view, R.id.btnM, R.id.descLayoutM, R.id.btnStartM, "M");
            setupCategoryButton(view, R.id.btnY, R.id.descLayoutY, R.id.btnStartY, "Y");
            setupCategoryButton(view, R.id.btnR, R.id.descLayoutR, R.id.btnStartR, "R");
            setupCategoryButton(view, R.id.btnWN, R.id.descLayoutWN, R.id.btnStartWN, "WN");

            // Dakuon
            setupCategoryButton(view, R.id.btnG, R.id.descLayoutG, R.id.btnStartG, "G");
            setupCategoryButton(view, R.id.btnZ, R.id.descLayoutZ, R.id.btnStartZ, "Z");
            setupCategoryButton(view, R.id.btnD, R.id.descLayoutD, R.id.btnStartD, "D");
            setupCategoryButton(view, R.id.btnB, R.id.descLayoutB, R.id.btnStartB, "B");

            // Handakuon
            setupCategoryButton(view, R.id.btnP, R.id.descLayoutP, R.id.btnStartP, "P");

            // Yoon
            setupCategoryButton(view, R.id.btnKY, R.id.descLayoutKY, R.id.btnStartKY, "KY");
            setupCategoryButton(view, R.id.btnGY, R.id.descLayoutGY, R.id.btnStartGY, "GY");
            setupCategoryButton(view, R.id.btnSH, R.id.descLayoutSH, R.id.btnStartSH, "SH");
            setupCategoryButton(view, R.id.btnJ, R.id.descLayoutJ, R.id.btnStartJ, "J");
            setupCategoryButton(view, R.id.btnCH, R.id.descLayoutCH, R.id.btnStartCH, "CH");
            setupCategoryButton(view, R.id.btnNY, R.id.descLayoutNY, R.id.btnStartNY, "NY");
            setupCategoryButton(view, R.id.btnHY, R.id.descLayoutHY, R.id.btnStartHY, "HY");
            setupCategoryButton(view, R.id.btnBY, R.id.descLayoutBY, R.id.btnStartBY, "BY");
            setupCategoryButton(view, R.id.btnMY, R.id.descLayoutMY, R.id.btnStartMY, "MY");
            setupCategoryButton(view, R.id.btnPY, R.id.descLayoutPY, R.id.btnStartPY, "PY");
            setupCategoryButton(view, R.id.btnRY, R.id.descLayoutRY, R.id.btnStartRY, "RY");

            Button btnLogOut = view.findViewById(R.id.btnLogOut);
            if (btnLogOut != null) {
                btnLogOut.setOnClickListener(v -> {
                    vibrate(50);
                    playSound(R.raw.correct);
                    showLogoutDialog();
                });
            }

            Button btnDeleteAccount = view.findViewById(R.id.btnDeleteAccount);
            if (btnDeleteAccount != null) {
                btnDeleteAccount.setOnClickListener(v -> {
                    vibrate(50);
                    playSound(R.raw.correct);
                    showDeleteAccountDialog();
                });
            }

            Button btnEnding = view.findViewById(R.id.btnEnding);
            if (btnEnding != null) {
                boolean ryUnlocked = scoreManager.isUnlocked("RY");
                String username = requireContext().getSharedPreferences("GameScores", Context.MODE_PRIVATE).getString("current_username", "");
                boolean isAdmin = "Admin".equals(username);

                if (ryUnlocked || isAdmin) {
                    btnEnding.setVisibility(View.VISIBLE);
                    btnEnding.setOnClickListener(v -> {
                        vibrate(50);
                        playSound(R.raw.clean_button);
                        if (requireActivity() instanceof ModeSelectActivity) {
                            ((ModeSelectActivity) requireActivity()).stopMusic();
                        }
                        Intent intent = new Intent(requireContext(), EndingActivity.class);
                        startActivity(intent);
                    });
                } else {
                    btnEnding.setVisibility(View.GONE);
                }
            }
        }

        private void showLogoutDialog() {
            View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_logout_confirm, null);
            AlertDialog dialog = new AlertDialog.Builder(requireContext())
                    .setView(dialogView)
                    .create();

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            ImageButton btnCancel = dialogView.findViewById(R.id.btnCancelLogout);
            ImageButton btnConfirm = dialogView.findViewById(R.id.btnConfirmLogout);

            if (btnCancel != null) {
                btnCancel.setOnClickListener(v -> {
                    vibrate(50);
                    playSound(R.raw.clean_button);
                    dialog.dismiss();
                });
            }

            if (btnConfirm != null) {
                btnConfirm.setOnClickListener(v -> {
                    vibrate(50);
                    playSound(R.raw.clean_button);
                    dialog.dismiss();
                    Intent intent = new Intent(requireContext(), AuthActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                });
            }

            dialog.show();
        }

        private void showDeleteAccountDialog() {
            View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_logout_confirm, null);
            AlertDialog dialog = new AlertDialog.Builder(requireContext())
                    .setView(dialogView)
                    .create();

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            TextView txtMessage = dialogView.findViewById(R.id.txtLogoutMessage);
            if (txtMessage != null) {
                txtMessage.setText(R.string.txtDeleteAccountMessage);
            }

            ImageButton btnCancel = dialogView.findViewById(R.id.btnCancelLogout);
            ImageButton btnConfirm = dialogView.findViewById(R.id.btnConfirmLogout);

            if (btnCancel != null) {
                btnCancel.setOnClickListener(v -> {
                    vibrate(50);
                    playSound(R.raw.clean_button);
                    dialog.dismiss();
                });
            }

            if (btnConfirm != null) {
                btnConfirm.setOnClickListener(v -> {
                    vibrate(50);
                    playSound(R.raw.clean_button);
                    dialog.dismiss();

                    SharedPreferences prefs = requireContext().getSharedPreferences("GameScores", Context.MODE_PRIVATE);
                    String username = prefs.getString("current_username", "");

                    if (!username.isEmpty()) {
                        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
                        boolean deleted = dbHelper.deleteUser(username);
                        if (deleted) {
                            // Clear all score and level progress from SharedPreferences
                            ScoreManager scoreManager = new ScoreManager(requireContext());
                            scoreManager.clearUserData(username);

                            prefs.edit().remove("current_username").apply();
                            Intent intent = new Intent(requireContext(), AuthActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            requireActivity().finish();
                        }
                    }
                });
            }

            dialog.show();
        }

        private void setupDifficultyButton(View root, int btnId, int layoutId, int descId) {
            Button btn = root.findViewById(btnId);
            View layout = root.findViewById(layoutId);
            View desc = root.findViewById(descId);

            if (btn != null) {
                // Use a separate animation instance for each button to avoid state sharing issues in fragments
                Animation btnPulse = AnimationUtils.loadAnimation(requireContext(), R.anim.pulse);
                btn.startAnimation(btnPulse);

                btn.setOnClickListener(v -> {
                    vibrate(50);
                    playSound(R.raw.confirm_tap);
                    toggleLayout(layout, slideDown);
                });

                btn.setOnLongClickListener(v -> {
                    vibrate(30);
                    playSound(R.raw.clean_button);
                    toggleLayout(desc, slideDown);
                    return true;
                });
            }
        }

        private void setupCategoryButton(View root, int btnId, int descLayoutId, int startBtnId, String category) {
            Button btn = root.findViewById(btnId);
            View descLayout = root.findViewById(descLayoutId);
            Button btnStart = root.findViewById(startBtnId);

            if (btn == null) return;

            boolean unlocked = scoreManager.isUnlocked(category);
            btn.setEnabled(unlocked);
            btn.setAlpha(unlocked ? 1.0f : 0.5f);

            if (unlocked) {
                // Use a separate animation instance for each button
                Animation btnPulse = AnimationUtils.loadAnimation(requireContext(), R.anim.pulse);
                btn.startAnimation(btnPulse);
            }

            btn.setOnClickListener(v -> {
                vibrate(50);
                playSound(R.raw.clean_button);
                toggleCategoryDesc(descLayout, slideInRight, slideOutLeft);
            });

            if (btnStart != null) {
                btnStart.setOnClickListener(v -> {
                    vibrate(80);
                    playSound(R.raw.teleport_sound);
                    if (requireActivity() instanceof ModeSelectActivity) {
                        ((ModeSelectActivity) requireActivity()).stopMusic();
                    }
                    try {
                        String className = "com.example.splashactivity." + category + "Challenge";
                        Class<?> activityClass = Class.forName(className);
                        Intent intent = new Intent(requireContext(), activityClass);
                        intent.putExtra("category", category);
                        startActivity(intent);
                    } catch (ClassNotFoundException e) {
                        e.printStackTrace();
                    }
                });
            }
        }

        private void toggleLayout(View layout, Animation anim) {
            if (layout == null) return;
            if (layout.getVisibility() == View.GONE) {
                layout.setVisibility(View.VISIBLE);
                layout.startAnimation(anim);
            } else {
                layout.setVisibility(View.GONE);
            }
        }

        private void toggleCategoryDesc(View layout, Animation inAnim, Animation outAnim) {
            if (layout == null) return;
            if (layout.getVisibility() == View.GONE) {
                layout.setVisibility(View.VISIBLE);
                layout.startAnimation(inAnim);
            } else {
                outAnim.setAnimationListener(new Animation.AnimationListener() {
                    @Override public void onAnimationStart(Animation animation) {}
                    @Override public void onAnimationEnd(Animation animation) {
                        layout.setVisibility(View.GONE);
                    }
                    @Override public void onAnimationRepeat(Animation animation) {}
                });
                layout.startAnimation(outAnim);
            }
        }

        private void playSound(int resId) {
            MediaPlayer mp = MediaPlayer.create(requireContext(), resId);
            if (mp != null) {
                mp.setOnCompletionListener(MediaPlayer::release);
                mp.start();
            }
        }

        private void vibrate(long duration) {
            Vibrator v = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    v.vibrate(duration);
                }
            }
        }
    }

    public static class LeaderboardFragment extends Fragment {
        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            View view = inflater.inflate(R.layout.fragment_leaderboard, container, false);
            RecyclerView rv = view.findViewById(R.id.rvLeaderboard);
            rv.setLayoutManager(new LinearLayoutManager(getContext()));
            
            DatabaseHelper dbHelper = new DatabaseHelper(getContext());
            List<LeaderboardAdapter.LeaderboardEntry> list = new ArrayList<>();
            Cursor cursor = dbHelper.getAllUsersSortedByScore();
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int userIdx = cursor.getColumnIndex(DatabaseHelper.COL_1);
                    int scoreIdx = cursor.getColumnIndex(DatabaseHelper.COL_3);
                    int killsIdx = cursor.getColumnIndex(DatabaseHelper.COL_4);
                    if (userIdx != -1 && scoreIdx != -1 && killsIdx != -1) {
                        list.add(new LeaderboardAdapter.LeaderboardEntry(
                                cursor.getString(userIdx), cursor.getInt(scoreIdx), cursor.getInt(killsIdx)));
                    }
                } while (cursor.moveToNext());
                cursor.close();
            }
            rv.setAdapter(new LeaderboardAdapter(list));
            return view;
        }
    }
}
