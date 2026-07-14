package com.example.rezeptapp;

import android.app.Activity;
import android.content.Intent;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class NavbarLogik {

    public static void initNavbar(final Activity currentActivity, BottomNavigationView navbar, int activeItemID) {
        // einfärben von aktivem navbar item
        navbar.setSelectedItemId(activeItemID);

        navbar.setOnItemSelectedListener(item ->{
            int itemID = item.getItemId();

            if (itemID == activeItemID) {
                return true;
            }

            if (itemID == R.id.navbarHome) {
                currentActivity.startActivity(new Intent(currentActivity, HomeActivity.class));
                currentActivity.overridePendingTransition(1, 0);
                currentActivity.finish();
                    return true;
            } else if (itemID == R.id.navbarNew) {
                currentActivity.startActivity(new Intent(currentActivity, NewRezeptActivity.class));
                currentActivity.overridePendingTransition(1, 0);
                currentActivity.finish();
                    return true;
            } else if (itemID == R.id.navbarProfile) {
                currentActivity.startActivity(new Intent(currentActivity, ProfileActivity.class));
                currentActivity.overridePendingTransition(1, 0);
                currentActivity.finish();
                    return true;
            } else if (itemID == R.id.navbarLogout) {
                FirebaseAuth.getInstance().signOut();
                currentActivity.startActivity(new Intent(currentActivity, MainActivity.class));
                currentActivity.finish();
            }
            return false;
        });
    }
}
