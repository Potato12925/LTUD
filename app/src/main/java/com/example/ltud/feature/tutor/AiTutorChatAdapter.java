package com.example.ltud.feature.tutor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ltud.R;
import com.example.ltud.feature.tutor.model.TutorCodeBlock;
import com.example.ltud.feature.tutor.model.TutorMessage;
import com.example.ltud.feature.tutor.model.TutorMicroSessionLink;

import java.util.HashSet;
import java.util.Set;

/**
 * RecyclerView adapter rendering date dividers, user messages, and structured AI Tutor responses.
 */
public class AiTutorChatAdapter extends ListAdapter<TutorMessage, RecyclerView.ViewHolder> {

    public interface Listener {
        void onHelpfulClick(@NonNull TutorMessage message);

        void onCopyCodeClick(@NonNull TutorCodeBlock codeBlock);

        void onListenClick(@NonNull TutorMessage message);

        void onOpenMicroSessionClick(@NonNull TutorMicroSessionLink link);
    }

    private static final int VIEW_TYPE_DATE = 0;
    private static final int VIEW_TYPE_USER = 1;
    private static final int VIEW_TYPE_AI = 2;

    private static final DiffUtil.ItemCallback<TutorMessage> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(@NonNull TutorMessage oldItem, @NonNull TutorMessage newItem) {
                    return oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull TutorMessage oldItem, @NonNull TutorMessage newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final Listener listener;
    private final Set<String> animatedMessageIds = new HashSet<>();
    private final Set<String> likedMessageIds = new HashSet<>();

    public AiTutorChatAdapter(@NonNull Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        TutorMessage.Sender sender = getItem(position).getSender();
        if (sender == TutorMessage.Sender.DATE_DIVIDER) {
            return VIEW_TYPE_DATE;
        }
        if (sender == TutorMessage.Sender.USER) {
            return VIEW_TYPE_USER;
        }
        return VIEW_TYPE_AI;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_DATE) {
            return new DateViewHolder(inflater.inflate(R.layout.item_tutor_date_divider, parent, false));
        }
        if (viewType == VIEW_TYPE_USER) {
            return new UserViewHolder(inflater.inflate(R.layout.item_tutor_user_message, parent, false));
        }
        return new AiViewHolder(inflater.inflate(R.layout.item_tutor_ai_message, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        TutorMessage message = getItem(position);
        if (holder instanceof DateViewHolder) {
            ((DateViewHolder) holder).bind(message);
        } else if (holder instanceof UserViewHolder) {
            ((UserViewHolder) holder).bind(message);
        } else if (holder instanceof AiViewHolder) {
            ((AiViewHolder) holder).bind(message);
        }
        if (animatedMessageIds.add(message.getId())) {
            TutorAnimations.animateEntrance(holder.itemView, position);
        } else {
            resetItemTransform(holder.itemView);
        }
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewDetachedFromWindow(holder);
        resetItemTransform(holder.itemView);
        if (holder instanceof AiViewHolder) {
            ((AiViewHolder) holder).cancelAnimations();
        }
    }

    private boolean toggleLikedMessage(@NonNull String messageId) {
        if (likedMessageIds.remove(messageId)) {
            return false;
        }
        likedMessageIds.add(messageId);
        return true;
    }

    private static void resetItemTransform(@NonNull View itemView) {
        itemView.animate().cancel();
        itemView.setAlpha(1f);
        itemView.setTranslationY(0f);
    }

    private static void bindOptionalText(@NonNull TextView view, @Nullable String text) {
        boolean hasText = text != null && !text.isEmpty();
        view.setText(hasText ? text : "");
        view.setVisibility(hasText ? View.VISIBLE : View.GONE);
    }

    private static boolean hasRenderableCodeBlock(@Nullable TutorCodeBlock codeBlock) {
        return codeBlock != null && !codeBlock.getLines().isEmpty();
    }

    static class DateViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvDateDivider;

        DateViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDateDivider = itemView.findViewById(R.id.tvDateDivider);
        }

        void bind(@NonNull TutorMessage message) {
            tvDateDivider.setText(message.getContent());
        }
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvContent;
        private final TextView tvTime;
        private final ImageView ivReadStatus;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvContent = itemView.findViewById(R.id.tvUserMessageContent);
            tvTime = itemView.findViewById(R.id.tvUserMessageTime);
            ivReadStatus = itemView.findViewById(R.id.ivUserReadStatus);
        }

        void bind(@NonNull TutorMessage message) {
            tvContent.setText(message.getContent());
            bindOptionalText(tvTime, message.getTimestampText());
            ivReadStatus.setVisibility(message.isRead() ? View.VISIBLE : View.GONE);
        }
    }

    class AiViewHolder extends RecyclerView.ViewHolder {
        private final Context context;
        private final View layoutAuthor;
        private final TextView tvAuthorName;
        private final TextView tvAuthorBullet;
        private final TextView tvAuthorRole;
        private final TextView tvContent;
        private final View layoutTipBox;
        private final TextView tvTipBox;
        private final View layoutCodeBlock;
        private final TextView tvCodeComment;
        private final TextView tvCodeBody;
        private final View dividerFooter;
        private final View layoutFooter;
        private final TextView tvFooterMeta;
        private final ImageButton btnHelpful;
        private final ImageButton btnCopyCode;
        private final ImageButton btnListen;
        private final View btnOpenMicroSession;
        private final TextView tvMicroSessionLabel;
        private final TextView tvTime;

        AiViewHolder(@NonNull View itemView) {
            super(itemView);
            this.context = itemView.getContext();
            layoutAuthor = itemView.findViewById(R.id.layoutAiAuthor);
            tvAuthorName = itemView.findViewById(R.id.tvAiAuthorName);
            tvAuthorBullet = itemView.findViewById(R.id.tvAiAuthorBullet);
            tvAuthorRole = itemView.findViewById(R.id.tvAiAuthorRole);
            tvContent = itemView.findViewById(R.id.tvAiMessageContent);
            layoutTipBox = itemView.findViewById(R.id.layoutAiTipBox);
            tvTipBox = itemView.findViewById(R.id.tvAiTipBox);
            layoutCodeBlock = itemView.findViewById(R.id.layoutAiCodeBlock);
            tvCodeComment = itemView.findViewById(R.id.tvCodeComment);
            tvCodeBody = itemView.findViewById(R.id.tvCodeBody);
            dividerFooter = itemView.findViewById(R.id.dividerAiFooter);
            layoutFooter = itemView.findViewById(R.id.layoutAiFooter);
            tvFooterMeta = itemView.findViewById(R.id.tvAiFooterMeta);
            btnHelpful = itemView.findViewById(R.id.btnHelpful);
            btnCopyCode = itemView.findViewById(R.id.btnCopyCode);
            btnListen = itemView.findViewById(R.id.btnListen);
            btnOpenMicroSession = itemView.findViewById(R.id.btnOpenMicroSession);
            tvMicroSessionLabel = itemView.findViewById(R.id.tvMicroSessionLabel);
            tvTime = itemView.findViewById(R.id.tvAiMessageTime);
        }

        void bind(@NonNull TutorMessage message) {
            bindAuthor(message);
            tvContent.setText(message.getContent());
            bindTipBox(message);
            bindCodeBlock(message.getCodeBlock());
            bindFooter(message);
            bindMicroSessionLink(message.getMicroSessionLink());
            bindOptionalText(tvTime, message.getTimestampText());
        }

        private void bindAuthor(@NonNull TutorMessage message) {
            String name = message.getAuthorName();
            String role = message.getAuthorRole();
            if (name == null && role == null) {
                layoutAuthor.setVisibility(View.GONE);
                return;
            }
            layoutAuthor.setVisibility(View.VISIBLE);
            tvAuthorName.setText(name != null ? name : "");
            tvAuthorRole.setText(role != null ? role : "");
            tvAuthorBullet.setVisibility(name != null && role != null ? View.VISIBLE : View.GONE);
        }

        private void bindTipBox(@NonNull TutorMessage message) {
            String tip = message.getTipText();
            if (tip == null || tip.isEmpty()) {
                layoutTipBox.setVisibility(View.GONE);
                return;
            }
            layoutTipBox.setVisibility(View.VISIBLE);
            tvTipBox.setText(TutorTextFormatter.formatInlineCode(
                    context,
                    tip,
                    message.getTipHighlightTokens(),
                    R.color.tutor_indigo_border_subtle,
                    R.color.tutor_indigo_dark_text));
        }

        private void bindCodeBlock(@Nullable TutorCodeBlock codeBlock) {
            if (!hasRenderableCodeBlock(codeBlock)) {
                layoutCodeBlock.setVisibility(View.GONE);
                return;
            }
            layoutCodeBlock.setVisibility(View.VISIBLE);
            bindOptionalText(tvCodeComment, codeBlock.getComment());
            tvCodeBody.setText(TutorTextFormatter.formatCodeLines(context, codeBlock.getLines()));
        }

        private void bindFooter(@NonNull TutorMessage message) {
            String meta = message.getFooterMeta();
            TutorCodeBlock codeBlock = message.getCodeBlock();
            boolean hasMeta = meta != null && !meta.isEmpty();
            boolean hasCode = hasRenderableCodeBlock(codeBlock);
            if (!hasMeta && !hasCode) {
                dividerFooter.setVisibility(View.GONE);
                layoutFooter.setVisibility(View.GONE);
                return;
            }
            dividerFooter.setVisibility(View.VISIBLE);
            layoutFooter.setVisibility(View.VISIBLE);
            tvFooterMeta.setText(hasMeta ? meta : "");

            bindHelpfulButton(message);
            bindCopyButton(hasCode ? codeBlock : null);
            btnListen.setOnClickListener(v -> {
                TutorAnimations.animatePop(v);
                listener.onListenClick(message);
            });
        }

        private void bindHelpfulButton(@NonNull TutorMessage message) {
            @ColorInt int activeColor = ContextCompat.getColor(context, R.color.welcome_primary);
            @ColorInt int inactiveColor = ContextCompat.getColor(context, R.color.tutor_caption);
            boolean isLiked = likedMessageIds.contains(message.getId());
            btnHelpful.setColorFilter(isLiked ? activeColor : inactiveColor);
            btnHelpful.setOnClickListener(v -> {
                boolean nowLiked = toggleLikedMessage(message.getId());
                TutorAnimations.animateLike(btnHelpful, nowLiked, activeColor, inactiveColor);
                if (nowLiked) {
                    listener.onHelpfulClick(message);
                }
            });
        }

        private void bindCopyButton(@Nullable TutorCodeBlock codeBlock) {
            if (codeBlock == null) {
                btnCopyCode.setVisibility(View.GONE);
                btnCopyCode.setOnClickListener(null);
                return;
            }
            btnCopyCode.setVisibility(View.VISIBLE);
            btnCopyCode.setOnClickListener(v -> {
                TutorAnimations.animatePop(v);
                listener.onCopyCodeClick(codeBlock);
            });
        }

        void cancelAnimations() {
            btnHelpful.animate().cancel();
            TutorAnimations.cancelLikeColorAnimator(btnHelpful);
            btnHelpful.setScaleX(1f);
            btnHelpful.setScaleY(1f);
            btnHelpful.setRotation(0f);
        }

        private void bindMicroSessionLink(@Nullable TutorMicroSessionLink link) {
            if (link == null) {
                btnOpenMicroSession.setVisibility(View.GONE);
                btnOpenMicroSession.setOnClickListener(null);
                return;
            }
            btnOpenMicroSession.setVisibility(View.VISIBLE);
            tvMicroSessionLabel.setText(link.getLabel());
            btnOpenMicroSession.setOnClickListener(v -> listener.onOpenMicroSessionClick(link));
        }
    }
}
