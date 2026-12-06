package com.musiconline.assistant.service;

import com.musiconline.assistant.dto.AssistantResponse;
import com.musiconline.assistant.dto.AssistantStatus;
import com.musiconline.catalog.dto.TrackQuery;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.catalog.service.TrackService;
import com.musiconline.common.api.PageResponse;
import com.musiconline.config.AssistantProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 音乐助手：把站内热门曲目作为上下文交给 Spring AI / 通义千问，
 * 未配置 DASHSCOPE_API_KEY 时返回可读的提示，不影响其他功能。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssistantService {

    private static final String SYSTEM_PROMPT = """
            你是 Music Online 的音乐助手。用简洁、友好的中文回答，控制在 150 字以内。
            你可以介绍平台功能：搜索、歌单、收藏、播放队列、评论、Jamendo 在线曲库。
            推荐歌曲时只能从下面的站内热门曲目中选择，不要编造不存在的曲名。
            如果用户问的问题与音乐无关，礼貌地把话题带回音乐。
            站内热门曲目：
            """;

    private final AssistantProperties properties;
    private final ObjectProvider<ChatModel> chatModelProvider;
    private final TrackService trackService;

    public AssistantStatus status() {
        return new AssistantStatus(properties.configured(), "dashscope");
    }

    public AssistantResponse chat(String message) {
        if (!properties.configured()) {
            return new AssistantResponse(false,
                    "AI 助手尚未配置。请在启动后端时设置 DASHSCOPE_API_KEY，"
                            + "或在 application.yml 中配置 DashScope 兼容地址。");
        }
        ChatModel chatModel = chatModelProvider.getIfAvailable();
        if (chatModel == null) {
            return new AssistantResponse(false, "AI 模型未初始化，请检查 Spring AI 配置。");
        }

        try {
            ChatResponse response = chatModel.call(new Prompt(List.of(
                    new SystemMessage(SYSTEM_PROMPT + catalogContext()),
                    new UserMessage(message.trim())
            )));
            String answer = response == null || response.getResult() == null
                    ? null
                    : response.getResult().getOutput().getText();
            return new AssistantResponse(true,
                    StringUtils.hasText(answer) ? answer : "我还没想好怎么回答，换个问法试试？");
        } catch (Exception ex) {
            log.warn("Music assistant call failed: {}", ex.getMessage());
            return new AssistantResponse(true, "AI 助手暂时不可用，请稍后再试。");
        }
    }

    private String catalogContext() {
        TrackQuery query = new TrackQuery();
        query.setSort("hot");
        query.setSize(8);
        PageResponse<TrackView> page = trackService.list(query);
        if (page.items() == null || page.items().isEmpty()) {
            return "（曲库暂时为空）";
        }
        StringBuilder builder = new StringBuilder();
        int index = 1;
        for (TrackView track : page.items()) {
            builder.append(index++)
                    .append(". 《").append(track.getTitle()).append("》— ")
                    .append(track.getArtistName() == null ? "未知歌手" : track.getArtistName());
            if (StringUtils.hasText(track.getGenre())) {
                builder.append("（").append(track.getGenre()).append("）");
            }
            builder.append("\n");
        }
        return builder.toString();
    }
}
