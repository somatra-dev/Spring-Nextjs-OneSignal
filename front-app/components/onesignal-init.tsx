"use client";

import { useEffect } from "react";
import OneSignal from "react-onesignal";

let hasInitializedOneSignal = false;

export default function OneSignalInit() {
  useEffect(() => {
    if (hasInitializedOneSignal) {
      return;
    }

    const appId = process.env.ONESIGNAL_APP_ID;
    if (!appId) {
      console.warn(
        "OneSignal skipped: NEXT_PUBLIC_ONESIGNAL_APP_ID is not configured.",
      );
      return;
    }

    let cancelled = false;
    const initOneSignal = async () => {
      try {
        await OneSignal.init({
          appId,
          allowLocalhostAsSecureOrigin: true,
        });

        if (!cancelled) {
          hasInitializedOneSignal = true;
        }
      } catch (error) {
        console.error("OneSignal initialization failed", error);
      }
    };

    void initOneSignal();

    return () => {
      cancelled = true;
    };
  }, []);

  return null;
}
