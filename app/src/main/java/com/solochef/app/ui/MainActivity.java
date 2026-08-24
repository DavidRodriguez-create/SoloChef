package com.solochef.app.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.solochef.app.R;
import com.solochef.app.databinding.ActivityMainBinding;
import com.solochef.app.ui.browse.BrowseFragment;
import com.solochef.app.ui.shopping.ShoppingFragment;
import com.solochef.app.ui.week.WeekFragment;

/**
 * The three steps of the v0.1 flow, one per tab: pick a dish, say how many people, get the list
 * (IDEA.md section 3, steps 1, 2 and 5).
 *
 * <p>Fragments are swapped rather than paged, and kept in the fragment manager once created, so
 * that a half-scrolled shopping list is still half-scrolled when you come back to it in the
 * supermarket.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG_BROWSE = "browse";
    private static final String TAG_WEEK = "week";
    private static final String TAG_SHOPPING = "shopping";

    private static final String STATE_TAB = "selectedTab";

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        binding.bottomNav.setOnItemSelectedListener(item -> {
            show(item.getItemId());
            return true;
        });

        int tab = savedInstanceState == null
                ? R.id.tab_browse
                : savedInstanceState.getInt(STATE_TAB, R.id.tab_browse);
        binding.bottomNav.setSelectedItemId(tab);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB, binding.bottomNav.getSelectedItemId());
    }

    private void show(int itemId) {
        String tag;
        if (itemId == R.id.tab_week) {
            tag = TAG_WEEK;
        } else if (itemId == R.id.tab_shopping) {
            tag = TAG_SHOPPING;
        } else {
            tag = TAG_BROWSE;
        }

        Fragment target = getSupportFragmentManager().findFragmentByTag(tag);
        androidx.fragment.app.FragmentTransaction transaction =
                getSupportFragmentManager().beginTransaction();

        for (Fragment existing : getSupportFragmentManager().getFragments()) {
            transaction.hide(existing);
        }
        if (target == null) {
            transaction.add(R.id.container, create(tag), tag);
        } else {
            transaction.show(target);
        }
        transaction.commit();

        setTitle(titleFor(tag));
    }

    private Fragment create(String tag) {
        switch (tag) {
            case TAG_WEEK:
                return new WeekFragment();
            case TAG_SHOPPING:
                return new ShoppingFragment();
            default:
                return new BrowseFragment();
        }
    }

    private int titleFor(String tag) {
        switch (tag) {
            case TAG_WEEK:
                return R.string.tab_week;
            case TAG_SHOPPING:
                return R.string.tab_shopping;
            default:
                return R.string.tab_browse;
        }
    }
}
