package com.example.kosku.util;

import androidx.annotation.DrawableRes;

import com.example.kosku.R;
import com.example.kosku.model.Facilities;

/** The line icon drawn next to each facility name. */
public final class FacilityIcons {

    private FacilityIcons() { }

    @DrawableRes
    public static int forName(String facility) {
        if (Facilities.AC.equals(facility)) return R.drawable.ic_fac_ac;
        if (Facilities.WIFI.equals(facility)) return R.drawable.ic_fac_wifi;
        if (Facilities.PRIVATE_BATH.equals(facility)) return R.drawable.ic_fac_bath;
        if (Facilities.PARKING.equals(facility)) return R.drawable.ic_fac_parking;
        if (Facilities.KITCHEN.equals(facility)) return R.drawable.ic_fac_kitchen;
        if (Facilities.LAUNDRY.equals(facility)) return R.drawable.ic_fac_laundry;
        return R.drawable.ic_check;
    }
}
