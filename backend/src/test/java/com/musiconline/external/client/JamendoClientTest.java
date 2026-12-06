package com.musiconline.external.client;

import com.musiconline.common.exception.BusinessException;
import com.musiconline.config.JamendoProperties;
import com.musiconline.external.dto.ExternalTrack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.startsWith;

class JamendoClientTest {

    private static final String SUCCESS_JSON = """
            {
              "headers": {"status": "success", "code": 0, "error_message": "", "results_count": 2},
              "results": [
                {
                  "id": "1848357",
                  "name": "manana sera tarde",
                  "duration": 272,
                  "artist_name": "fankel",
                  "album_name": "manana sera tarde",
                  "license_ccurl": "http://creativecommons.org/licenses/by-nc-nd/3.0/",
                  "album_image": "https://usercontent.jamendo.com/album-1848357.jpg",
                  "audio": "https://prod-1.storage.jamendo.com/?trackid=1848357&format=mp32",
                  "shareurl": "https://www.jamendo.com/track/1848357"
                },
                {
                  "id": "2",
                  "name": "No audio",
                  "duration": 100,
                  "artist_name": "unknown",
                  "audio": ""
                }
              ]
            }
            """;

    private JamendoClient client(JamendoProperties properties, RestClient.Builder builder) {
        RestClient restClient = builder.baseUrl(properties.baseUrl()).build();
        return new JamendoClient(properties, restClient);
    }

    private JamendoProperties properties(String clientId) {
        return new JamendoProperties(clientId, "https://api.jamendo.com/v3.0", 20, Duration.ofSeconds(2));
    }

    @Test
    @DisplayName("解析 Jamendo 搜索响应并过滤无音频曲目")
    void parsesSearchResponse() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(startsWith("https://api.jamendo.com/v3.0/tracks/")))
                .andExpect(method(HttpMethod.GET))
                .andExpect(queryParam("client_id", "test-client"))
                .andExpect(queryParam("search", "jazz"))
                .andExpect(queryParam("audioformat", "mp32"))
                .andRespond(withSuccess(SUCCESS_JSON, MediaType.APPLICATION_JSON));

        List<ExternalTrack> tracks = client(properties("test-client"), builder).search("jazz", 10);

        assertThat(tracks).hasSize(1);
        ExternalTrack track = tracks.get(0);
        assertThat(track.id()).isEqualTo("1848357");
        assertThat(track.title()).isEqualTo("manana sera tarde");
        assertThat(track.artistName()).isEqualTo("fankel");
        assertThat(track.durationSeconds()).isEqualTo(272);
        assertThat(track.audioUrl()).contains("trackid=1848357");
        assertThat(track.licenseLabel()).isEqualTo("CC BY-NC-ND 3.0");
        assertThat(track.provider()).isEqualTo("jamendo");
        server.verify();
    }

    @Test
    @DisplayName("Jamendo 返回失败状态时抛出外部曲库异常")
    void rejectsFailedHeader() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(startsWith("https://api.jamendo.com/v3.0/tracks/")))
                .andRespond(withSuccess("""
                        {"headers":{"status":"failed","code":5,"error_message":"Invalid Client Id"},"results":[]}
                        """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client(properties("bad"), builder).search("jazz", 10))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("client_id");
    }

    @Test
    @DisplayName("Jamendo HTTP 错误转换为 502 业务异常")
    void wrapsHttpError() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(startsWith("https://api.jamendo.com/v3.0/tracks/")))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client(properties("test-client"), builder).search("jazz", 10))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("暂时不可用");
    }

    @Test
    @DisplayName("未配置 client_id 时直接拒绝搜索")
    void rejectsMissingClientId() {
        RestClient.Builder builder = RestClient.builder();
        assertThatThrownBy(() -> client(properties(""), builder).search("jazz", 10))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("client_id");
    }
}
