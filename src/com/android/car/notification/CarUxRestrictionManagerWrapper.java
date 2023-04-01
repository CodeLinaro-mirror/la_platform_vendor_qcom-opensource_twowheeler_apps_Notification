/*
 * Copyright (C) 2018 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License
 */
/*
 * Changes from Qualcomm Innovation Center are provided under the following license:
 *
 * Copyright (c) 2023 Qualcomm Innovation Center, Inc. All rights reserved.
 * SPDX-License-Identifier: BSD-3-Clause-Clear
 */

package com.android.car.notification;

import codelinaro.bike.drivingstate.BikeUxRestrictions;
import codelinaro.bike.drivingstate.BikeUxRestrictionsManager;
import codelinaro.bike.drivingstate.BikeUxRestrictionsManager.OnUxRestrictionsChangedListener;
import android.util.Log;

/**
 * Used as a proxy and delegator of Ux Restriction state changes to the
 * {@link BikeUxRestrictionsManager} due to the fact that {@link BikeUxRestrictionsManager} can only
 * have one registered listener.
 * <p>
 * This was written not to be a general solution as that responsibility should be in an future api
 * change of the {@link BikeUxRestrictionsManager}.
 * This class uses setter inject due to the current nature of the asynchronous depenancy creation
 * when using the Car api
 */
public class CarUxRestrictionManagerWrapper implements OnUxRestrictionsChangedListener {
    private static final String TAG = "CarUxRestrictionManager";

    private CarNotificationView mCarNotificationView;
    private CarHeadsUpNotificationManager mCarHeadsUpNotificationManager;
    private BikeUxRestrictionsManager mCarUxRestrictionsManager;

    /**
     * Forwards state change to {@link CarHeadsUpNotificationManager} and
     * {@link CarNotificationView} if they've been set.
     *
     * @param restrictionInfo The latest restiction state
     */
    @Override
    public void onUxRestrictionsChanged(BikeUxRestrictions restrictionInfo) {
        // This is done in this manner (and not a list) to give the next person pause
        // and check if the implementation of BikeUxRestrictionsManager has been updated to handle
        // multiple listeners and delete this class if so.
        if (mCarHeadsUpNotificationManager != null) {
            mCarHeadsUpNotificationManager.onUxRestrictionsChanged(restrictionInfo);
        }
        if (mCarNotificationView != null) {
            mCarNotificationView.onUxRestrictionsChanged(restrictionInfo);
        }
    }

    /**
     * Set the {@link CarNotificationView} that should be notified on ux restriction state changes
     *
     * @param carNotificationView {@code null} to turn off notifications
     */
    public void setCarNotificationView(CarNotificationView carNotificationView) {
        mCarNotificationView = carNotificationView;
    }

    /**
     * set the {@link CarHeadsUpNotificationManager} that should be notified on ux restriction
     * state changes
     *
     * @param carHeadsUpNotificationManager {@code null} to turn off notifications
     */
    public void setCarHeadsUpNotificationManager(
            CarHeadsUpNotificationManager carHeadsUpNotificationManager) {
        mCarHeadsUpNotificationManager = carHeadsUpNotificationManager;
    }

    /**
     * Set the {@link BikeUxRestrictionsManager} that will be used as the source of data. The
     * setter self registers as a listener as it's expected to be called from a connection listener
     * when a connection to the car api is established.
     *
     * @param carUxRestrictionsManager The BikeUxRestrictionsManager to proxy to
     */
    public void setCarUxRestrictionsManager(BikeUxRestrictionsManager carUxRestrictionsManager) {
        mCarUxRestrictionsManager = carUxRestrictionsManager;
        try {
            mCarUxRestrictionsManager.registerListener(this);
        } catch (RuntimeException e) {
            Log.w(TAG, "Failed to register for ux restiction changes ", e);
        }
    }

    /**
     * Proxy to the same call on BikeUxRestrictionsManager
     *
     * @return BikeUxRestrictions The current restictions
     * @throws RuntimeException Thrown if the Car service is unavailable
     */
    public BikeUxRestrictions getCurrentCarUxRestrictions() throws RuntimeException {
        if (mCarUxRestrictionsManager == null) {
            throw new RuntimeException();
        }
        return mCarUxRestrictionsManager.getCurrentCarUxRestrictions();
    }
}
