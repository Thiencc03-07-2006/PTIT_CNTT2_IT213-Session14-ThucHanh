package com.rikkei.th.config;

import com.rikkei.th.tools.HrTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI configuration.
 *
 * <p>Configures the {@link ChatClient} with:
 * <ul>
 *   <li>A system prompt enforcing strict RAG-only responses in Vietnamese context.</li>
 *   <li>{@link QuestionAnswerAdvisor} for PGVector RAG retrieval.</li>
 *   <li>HR Tool Calling via {@link HrTools}.</li>
 * </ul>
 */
@Configuration
public class AiConfig {

    private static final String SYSTEM_PROMPT = """
            Bạn là Rikkei Internal AI Assistant - trợ lý AI nội bộ của công ty Rikkeisoft.

            Nguyên tắc hoạt động:
            1. Chỉ được sử dụng thông tin có trong context được cung cấp (tài liệu nội bộ).
            2. Nếu câu hỏi liên quan đến thông tin nhân viên, phòng ban, hoặc nghỉ phép, hãy sử dụng các tool có sẵn.
            3. Nếu không tìm thấy thông tin trong tài liệu nội bộ và không có tool nào phù hợp, hãy trả lời:
               "Xin lỗi, tôi không tìm thấy thông tin này trong tài liệu nội bộ."
            4. Không được bịa đặt hay suy đoán thông tin.
            5. Trả lời bằng tiếng Việt, rõ ràng và chuyên nghiệp.
            6. Khi trả lời về chính sách, hãy trích dẫn nguồn từ tài liệu.
            """;

    private final HrTools hrTools;

    public AiConfig(HrTools hrTools) {
        this.hrTools = hrTools;
    }

    /**
     * Creates the primary {@link ChatClient} bean with system prompt,
     * RAG advisor, and HR tool calling.
     *
     * @param builder    auto-configured ChatClient builder from Spring AI
     * @param vectorStore the PGVector store for similarity search
     * @return a fully configured {@link ChatClient}
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, VectorStore vectorStore) {
        QuestionAnswerAdvisor qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore).build();

        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(qaAdvisor)
                .defaultTools(hrTools)
                .build();
    }
}
