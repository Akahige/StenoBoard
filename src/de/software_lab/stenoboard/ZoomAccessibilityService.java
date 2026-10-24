// 22oct26 Software Lab. Alexander Burger

package de.software_lab.stenoboard;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.MagnificationConfig;
import android.view.accessibility.AccessibilityEvent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

public class ZoomAccessibilityService extends AccessibilityService {
   private boolean ReceiverRegistered;
   final MagnificationController Controller = getMagnificationController();

   private final BroadcastReceiver ZoomReceiver = new BroadcastReceiver() {
      @Override public void onReceive(Context context, Intent intent) {
         if ("de.software_lab.stenoboard.action.ZOOM".equals(intent.getAction())) {
            float scale = intent.getFloatExtra("scale", 2f);
            if (scale == 0.0f)
               Controller.reset(true);
            else {
               MagnificationConfig config = new MagnificationConfig.Builder()
                  .setMode(MagnificationConfig.MAGNIFICATION_MODE_FULLSCREEN)
                  .setScale(scale)
                  .setCenterX(intent.getFloatExtra("centerX", 0f))
                  .setCenterY(intent.getFloatExtra("centerY", 0f))
                  .build();
               Controller.setMagnificationConfig(config, true);
            }
         }
      }
   };

   @Override protected void onServiceConnected() {
      super.onServiceConnected();
      if (!ReceiverRegistered) {
         registerReceiver(ZoomReceiver,
            new IntentFilter("de.software_lab.stenoboard.action.ZOOM"),
            Context.RECEIVER_NOT_EXPORTED );
         ReceiverRegistered = true;
      }
   }

   @Override public void onDestroy() {
      if (ReceiverRegistered) {
         unregisterReceiver(ZoomReceiver);
         ReceiverRegistered = false;
      }
      super.onDestroy();
   }

   @Override public void onAccessibilityEvent(AccessibilityEvent event) {}

   @Override public void onInterrupt() {}
}
