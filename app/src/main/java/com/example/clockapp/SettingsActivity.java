package com.example.clockapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SeekBarPreference;
import com.example.clockapp.utils.PreferencesHelper;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(android.R.id.content, new SettingsFragment())
                .commit();
    }

    public static class SettingsFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.preferences, rootKey);

            // Обновляем все summary при открытии
            updateAllSummaries();
        }

        private void updateAllSummaries() {
            updateSummary(findPreference("city_name"));
            updateSummary(findPreference("clock_size"));
            updateSummary(findPreference("date_size"));
            updateSummary(findPreference("brightness_level"));
            updateSummary(findPreference("night_start"));
            updateSummary(findPreference("night_end"));
            updateSummary(findPreference("clock_style"));
            updateSummary(findPreference("app_theme"));
            updateSummary(findPreference("clock_font"));
        }

        private void updateSummary(Preference pref) {
            if (pref == null) return;

            if (pref instanceof ListPreference) {
                ListPreference lp = (ListPreference) pref;
                pref.setSummary(lp.getEntry());
            } else if (pref instanceof EditTextPreference) {
                EditTextPreference ep = (EditTextPreference) pref;
                pref.setSummary(ep.getText());
            } else if (pref instanceof SeekBarPreference) {
                SeekBarPreference sb = (SeekBarPreference) pref;
                pref.setSummary(String.valueOf(sb.getValue()));
            }
        }

        @Override
        public void onResume() {
            super.onResume();
            // Обновляем при возврате
            updateAllSummaries();
        }

        // 🔥 Главное: обновление в реальном времени
        @Override
        public void onDisplayPreferenceDialog(Preference preference) {
            if (preference instanceof SeekBarPreference) {
                SeekBarPreference sbp = (SeekBarPreference) preference;
                sbp.setOnPreferenceChangeListener((pref, newValue) -> {
                    // Обновляем summary сразу
                    pref.setSummary(newValue.toString());
                    return true;
                });
            }
            super.onDisplayPreferenceDialog(preference);
        }
    }
}