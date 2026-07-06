package com.cursorpractice.app.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * アプリケーション全体の統合テスト。
 * Spring コンテキストを起動し、HTTP リクエスト経由で認証まわりの動作を検証する。
 */
@SpringBootTest
@AutoConfigureMockMvc  // 実際の HTTP サーバーを立てずに MockMvc でリクエストをシミュレート
@ActiveProfiles("test") // application-test.yml の設定（H2 等）を使用
class AppIntegrationTest {

    /** コントローラへの HTTP リクエストを模擬するためのクライアント */
    @Autowired
    private MockMvc mockMvc;

    /** ログイン画面は未認証でもアクセスできること */
    @Test
    void loginPage_isAccessible() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    /** ダッシュボードは未認証だとログイン画面へリダイレクトされること */
    @Test
    void dashboard_requiresAuthentication() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    /** 認証済みユーザーはダッシュボードにアクセスできること */
    @Test
    @WithMockUser(username = "admin@example.com") // ログイン済み状態を模擬
    void dashboard_isAccessibleWhenAuthenticated() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }
}
