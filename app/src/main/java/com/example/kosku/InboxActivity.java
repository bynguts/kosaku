package com.example.kosku;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.adapter.ConversationAdapter;
import com.example.kosku.data.DatabaseHelper;
import com.example.kosku.data.SessionManager;
import com.example.kosku.model.Conversation;
import com.example.kosku.util.SystemBars;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/** Messages: every chat with kos owners, the latest first. */
public class InboxActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private long userId;
    private ConversationAdapter adapter;
    private View emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBars.enableLight(this);
        setContentView(R.layout.activity_inbox);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = DatabaseHelper.getInstance(this);
        userId = new SessionManager(this).getUserId();
        if (userId == -1) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvTopTitle)).setText(R.string.messages_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView recycler = findViewById(R.id.recyclerConversations);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        // Explicit Intent with the kos id of the chat
        adapter = new ConversationAdapter(conversation -> ChatActivity.open(this, conversation.kosId));
        recycler.setAdapter(adapter);

        emptyView = findViewById(R.id.emptyView);
        ((ImageView) findViewById(R.id.ivEmptyIcon)).setImageResource(R.drawable.ic_chat);
        ((TextView) findViewById(R.id.tvEmptyTitle)).setText(R.string.empty_messages_title);
        ((TextView) findViewById(R.id.tvEmptyMessage)).setText(R.string.empty_messages_message);
        MaterialButton action = findViewById(R.id.btnEmptyAction);
        action.setVisibility(View.VISIBLE);
        action.setText(R.string.explore_kos);
        action.setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, SearchActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        db.processOwnerReplies(userId);
        List<Conversation> conversations = db.getConversations(userId);
        adapter.setData(conversations);
        emptyView.setVisibility(conversations.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
