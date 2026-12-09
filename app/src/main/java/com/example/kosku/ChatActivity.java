package com.example.kosku;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.adapter.ChatAdapter;
import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.ChatMessage;
import com.example.kosku.model.Kos;
import com.example.kosku.util.FormatUtils;
import com.example.kosku.util.KosImageHelper;
import com.example.kosku.util.OwnerBot;
import com.example.kosku.util.SystemBars;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Chat with the owner of one kos (kos id as an Intent extra). Messages are stored in the
 * SQLite "messages" table. Kosaku has no real owners, so OwnerBot answers after a short
 * "typing" pause, using the kos data.
 */
public class ChatActivity extends AppCompatActivity {

    public static final String EXTRA_KOS_ID = "extra_kos_id";
    private static final long REPLY_DELAY_MS = 1500;

    /** Explicit Intent to the chat about one kos. */
    public static void open(Activity from, long kosId) {
        Intent intent = new Intent(from, ChatActivity.class);
        intent.putExtra(EXTRA_KOS_ID, kosId);
        from.startActivity(intent);
    }

    private DatabaseHelper db;
    private long userId;
    private Kos kos;
    private final ChatAdapter adapter = new ChatAdapter();
    private RecyclerView recycler;
    private EditText inputMessage;
    private View btnSend;
    private TextView tvTyping;
    private final Handler handler = new Handler(Looper.getMainLooper());
    /** Owner replies still to be sent (they are sent right away if the screen closes). */
    /** Owner answers already saved but still "being typed" (hidden for a moment). */
    private final Set<Long> typingReplies = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_chat);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // The keyboard pushes the input up instead of covering it
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        userId = new SessionManager(this).getUserId();
        kos = db.getKosById(getIntent().getLongExtra(EXTRA_KOS_ID, -1));
        if (kos == null || userId == -1) {
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvOwnerInitial)).setText(DetailKosActivity.initialOf(kos.getOwnerName()));
        ((TextView) findViewById(R.id.tvOwnerName)).setText(kos.getOwnerName());
        ((TextView) findViewById(R.id.tvOwnerSub)).setText(getString(R.string.owner_of, kos.getName()));
        KosImageHelper.bind(findViewById(R.id.imgKos), kos.getId(), kos.getColorIndex(), 6);
        ((TextView) findViewById(R.id.tvKosName)).setText(kos.getName());
        String rooms = kos.isFull() ? getString(R.string.rooms_full) : getResources().getQuantityString(
                R.plurals.rooms_left, kos.getRoomsAvailable(), kos.getRoomsAvailable());
        ((TextView) findViewById(R.id.tvKosPrice)).setText(getString(R.string.kos_type_area,
                getString(R.string.price_per_month, FormatUtils.rupiah(kos.getPrice())), rooms));
        findViewById(R.id.kosRow).setOnClickListener(v -> DetailKosActivity.open(this, kos.getId(), null));
        findViewById(R.id.btnCall).setOnClickListener(v -> callOwner());

        recycler = findViewById(R.id.recyclerMessages);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recycler.setLayoutManager(layoutManager);
        recycler.setAdapter(adapter);
        tvTyping = findViewById(R.id.tvTyping);
        tvTyping.setText(getString(R.string.chat_typing, kos.getOwnerName()));

        inputMessage = findViewById(R.id.inputMessage);
        btnSend = findViewById(R.id.btnSend);
        inputMessage.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                btnSend.setEnabled(s.toString().trim().length() > 0);
            }
        });
        btnSend.setOnClickListener(v -> {
            send(inputMessage.getText().toString());
            inputMessage.setText("");
        });
        buildQuickQuestions();

        // First visit: the owner says hello
        if (db.getMessages(userId, kos.getId()).isEmpty()) {
            db.sendMessage(new ChatMessage(userId, kos.getId(), ChatMessage.FROM_OWNER, OwnerBot.greeting(kos)));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (kos != null) {
            db.processOwnerReplies(userId);
            reload();
        }
    }

    @Override
    protected void onDestroy() {
        // The answers are already saved; only their "typing" delay is dropped
        handler.removeCallbacksAndMessages(null);
        typingReplies.clear();
        super.onDestroy();
    }

    private void buildQuickQuestions() {
        ChipGroup group = findViewById(R.id.groupQuick);
        int[] questions = {R.string.quick_available, R.string.quick_visit, R.string.quick_electricity,
                R.string.quick_deposit, R.string.quick_parking};
        for (int question : questions) {
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_choice_chip, group, false);
            chip.setCheckable(false);
            chip.setText(question);
            chip.setOnClickListener(v -> send(getString(question)));
            group.addView(chip);
        }
    }

    private void send(String text) {
        String body = text.trim();
        if (body.isEmpty()) {
            return;
        }
        db.sendMessage(new ChatMessage(userId, kos.getId(), ChatMessage.FROM_USER, body));
        // The answer is saved right away, so it is never lost if the app is closed,
        // but it stays hidden while the owner "types" for a moment
        long replyId = db.sendMessage(new ChatMessage(userId, kos.getId(), ChatMessage.FROM_OWNER,
                OwnerBot.reply(kos, body)));
        typingReplies.add(replyId);
        tvTyping.setVisibility(View.VISIBLE);
        reload();
        handler.postDelayed(() -> {
            typingReplies.remove(replyId);
            tvTyping.setVisibility(typingReplies.isEmpty() ? View.GONE : View.VISIBLE);
            reload();
        }, REPLY_DELAY_MS);
    }

    private void reload() {
        List<ChatMessage> messages = new ArrayList<>();
        for (ChatMessage message : db.getMessages(userId, kos.getId())) {
            if (!typingReplies.contains(message.getId())) {
                messages.add(message);
            }
        }
        db.markChatRead(userId, kos.getId());
        adapter.setData(messages);
        if (adapter.getItemCount() > 0) {
            recycler.scrollToPosition(adapter.getItemCount() - 1);
        }
    }

    /** Implicit Intent: open the phone app with the owner's number. */
    private void callOwner() {
        try {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + kos.getOwnerPhone())));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show();
        }
    }
}
