package com.musiconline.assistant.service;

import com.musiconline.assistant.dto.AssistantResponse;
import com.musiconline.catalog.dto.TrackQuery;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.catalog.service.TrackService;
import com.musiconline.common.api.PageResponse;
import com.musiconline.config.AssistantProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.ObjectProvider;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AssistantServiceTest {

    @SuppressWarnings("unchecked")
    private final ObjectProvider<ChatModel> provider = mock(ObjectProvider.class);
    private final ChatModel chatModel = mock(ChatModel.class);
    private final TrackService trackService = mock(TrackService.class);

    private TrackView trackView() {
        TrackView view = new TrackView();
        view.setId(5L);
        view.setTitle("城市温度");
        view.setArtistName("北纬三十度");
        view.setGenre("Pop");
        return view;
    }

    @Test
    @DisplayName("已配置时调用 Spring AI 并返回答案")
    void answersWhenConfigured() {
        when(provider.getIfAvailable()).thenReturn(chatModel);
        when(trackService.list(any(TrackQuery.class)))
                .thenReturn(PageResponse.of(List.of(trackView()), 1, 1, 8));
        when(chatModel.call(any(Prompt.class))).thenReturn(new ChatResponse(
                List.of(new Generation(new AssistantMessage("可以试试《城市温度》。")))));

        AssistantService service = new AssistantService(
                new AssistantProperties("dashscope-key"), provider, trackService);

        AssistantResponse response = service.chat("推荐一首适合夜晚的歌");

        assertThat(response.configured()).isTrue();
        assertThat(response.answer()).contains("城市温度");
    }

    @Test
    @DisplayName("未配置 key 时返回提示且不调用模型")
    void returnsHintWhenUnconfigured() {
        AssistantService service = new AssistantService(
                new AssistantProperties(""), provider, trackService);

        AssistantResponse response = service.chat("推荐一首歌");

        assertThat(response.configured()).isFalse();
        assertThat(response.answer()).contains("DASHSCOPE_API_KEY");
        verifyNoInteractions(chatModel, trackService);
    }
}
