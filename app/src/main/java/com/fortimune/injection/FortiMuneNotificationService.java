package com.fortimune.injection;
import androidx.annotation.Keep;
import com.onesignal.notifications.INotificationReceivedEvent;
import com.onesignal.notifications.INotificationServiceExtension;
import org.json.JSONObject;
@Keep public class FortiMuneNotificationService implements INotificationServiceExtension {
 @Override public void onNotificationReceived(INotificationReceivedEvent event) {
  JSONObject data=event.getNotification().getAdditionalData();
  if(data==null)return;
  if(data.optBoolean("nativeChallenge")) {
   event.preventDefault();FortiMuneApplication.captureProof(data);return;
  }
  String owner=event.getContext().getSharedPreferences("fortimune_push63",0).getString("owner","");
  if(!data.optString("userId").isEmpty() && !owner.equals(data.optString("userId"))){event.preventDefault();return;}
  // IVAS 1.9.7: tell the server this push reached the phone (✓✓ for Eng. Mostafa). Only the notice id and this
  // device's own OneSignal subscription id are sent; any failure is ignored and never affects the notification.
  final String noticeId=data.optString("id","");
  if(noticeId.isEmpty() || noticeId.startsWith("test-"))return;
  new Thread(() -> {
   try {
    String sub=com.onesignal.OneSignal.getUser().getPushSubscription().getId();
    if(sub==null || sub.isEmpty())return;
    JSONObject body=new JSONObject();body.put("p_notice_id",noticeId);body.put("p_endpoint","onesignal:"+sub);
    java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL("https://wysthgotuzqqidsxyobw.supabase.co/rest/v1/rpc/ivas_push_delivered16").openConnection();
    c.setRequestMethod("POST");c.setConnectTimeout(10000);c.setReadTimeout(10000);c.setDoOutput(true);
    c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("apikey","sb_publishable_OcrZKZ_wXEpnypKNGA_gCA_BULRAoUC");
    try(java.io.OutputStream os=c.getOutputStream()){os.write(body.toString().getBytes("UTF-8"));}
    c.getResponseCode();c.disconnect();
   } catch(Throwable ignored) {}
  }).start();
 }
}
