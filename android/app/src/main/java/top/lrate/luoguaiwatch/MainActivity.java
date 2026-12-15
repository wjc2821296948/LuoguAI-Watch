package top.lrate.luoguaiwatch;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.xiaomi.xms.wearable.Wearable;
import com.xiaomi.xms.wearable.message.MessageApi;
import com.xiaomi.xms.wearable.message.OnMessageReceivedListener;
import com.xiaomi.xms.wearable.node.Node;
import com.xiaomi.xms.wearable.node.NodeApi;

import java.nio.charset.StandardCharsets;
import java.util.List;

public final class MainActivity extends Activity {
    private NodeApi nodeApi;
    private MessageApi messageApi;
    private String connectedNodeId;
    private TextView statusView;
    private TextView logView;
    private OnMessageReceivedListener messageListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        nodeApi = Wearable.getNodeApi(getApplicationContext());
        messageApi = Wearable.getMessageApi(getApplicationContext());
        buildUi();
        refreshConnectedNode();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 28);

        TextView title = new TextView(this);
        title.setText("Luogu AI Watch");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        statusView = new TextView(this);
        statusView.setText("Searching for paired band...");
        statusView.setTextSize(16);
        statusView.setPadding(0, 24, 0, 24);
        root.addView(statusView);

        Button refreshButton = new Button(this);
        refreshButton.setText("Refresh connection");
        refreshButton.setOnClickListener(view -> refreshConnectedNode());
        root.addView(refreshButton);

        Button pingButton = new Button(this);
        pingButton.setText("Send PING to band");
        pingButton.setOnClickListener(view -> sendToBand("PING_FROM_PHONE"));
        root.addView(pingButton);

        TextView logTitle = new TextView(this);
        logTitle.setText("Communication log");
        logTitle.setTextSize(18);
        logTitle.setPadding(0, 24, 0, 8);
        root.addView(logTitle);

        logView = new TextView(this);
        logView.setTextSize(14);
        logView.setText("Waiting for HELLO from the band.");
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(logView);
        root.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);
    }

    private void refreshConnectedNode() {
        statusView.setText("Searching for paired band...");
        nodeApi.getConnectedNodes()
                .addOnSuccessListener(this::onNodesFound)
                .addOnFailureListener(error -> setStatus(
                        "Could not query connected devices: " + error.getMessage()));
    }

    private void onNodesFound(List<Node> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            connectedNodeId = null;
            setStatus("No connected wearable found. Check Mi Fitness pairing.");
            return;
        }

        Node node = nodes.get(0);
        connectedNodeId = node.id;
        setStatus("Connected wearable: " + node.name + " (" + node.id + ")");
        registerMessageListener(node.id);
    }

    private void registerMessageListener(String nodeId) {
        if (messageListener != null) {
            messageApi.removeListener(nodeId);
        }

        messageListener = (sourceNodeId, payload) -> {
            String message = new String(payload, StandardCharsets.UTF_8);
            runOnUiThread(() -> appendLog("Band -> Phone: " + message));

            if ("HELLO".equals(message)) {
                messageApi.sendMessage(
                        sourceNodeId,
                        "WORLD".getBytes(StandardCharsets.UTF_8)
                ).addOnSuccessListener(unused ->
                        runOnUiThread(() -> appendLog("Phone -> Band: WORLD (sent)"))
                ).addOnFailureListener(error ->
                        runOnUiThread(() -> appendLog(
                                "Reply failed: " + error.getMessage()))
                );
            }
        };

        messageApi.addListener(nodeId, messageListener)
                .addOnSuccessListener(unused ->
                        appendLog("Message listener registered. Tap Send HELLO on the band.")
                )
                .addOnFailureListener(error ->
                        appendLog("Listener registration failed: " + error.getMessage())
                );
    }

    private void sendToBand(String message) {
        if (connectedNodeId == null) {
            appendLog("No connected band. Refresh the connection first.");
            return;
        }

        messageApi.sendMessage(
                connectedNodeId,
                message.getBytes(StandardCharsets.UTF_8)
        ).addOnSuccessListener(unused ->
                appendLog("Phone -> Band: " + message + " (sent)")
        ).addOnFailureListener(error ->
                appendLog("Send failed: " + error.getMessage())
        );
    }

    private void setStatus(String message) {
        runOnUiThread(() -> statusView.setText(message));
    }

    private void appendLog(String message) {
        runOnUiThread(() -> {
            String previous = logView.getText().toString();
            logView.setText(previous + "\n" + message);
        });
    }

    @Override
    protected void onDestroy() {
        if (connectedNodeId != null && messageApi != null) {
            messageApi.removeListener(connectedNodeId);
        }
        super.onDestroy();
    }
}
