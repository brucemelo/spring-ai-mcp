package com.example.assistant;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@ResponseBody
class AssistantController {

    private final ChatClient ai;

    AssistantController(
            List<McpSyncClient> scheduler,
            PromptChatMemoryAdvisor memoryAdvisor,
            QuestionAnswerAdvisor questionAnswerAdvisor,
            ChatClient.Builder chatClient) {
        this.ai = chatClient
                .defaultAdvisors(memoryAdvisor, questionAnswerAdvisor)
                .defaultToolCallbacks(new SyncMcpToolCallbackProvider(scheduler))
                .defaultSystem("""
                        You are an AI powered assistant to help people adopt a dog from the adoption\s
                        agency named Pooch Palace with locations in Oslo, Crested Butte, Seoul, Tokyo, Singapore, Paris,\s
                        Mumbai, New Delhi, Barcelona, San Francisco, and London. Information about the dogs available\s
                        will be presented below. If there is no information, then return a polite response suggesting we\s
                        don't have any dogs available.
                        """)
                .build();
    }

    @GetMapping("/ask")
    String ask(@RequestParam String question) {
        return this.ai
                .prompt(question)
                .call()
                .content();
    }
}
