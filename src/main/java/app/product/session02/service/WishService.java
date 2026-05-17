package app.product.session02.service;

import app.product.session02.exception.InvalidWishException;
import app.product.session02.exception.NoWishesLeftException;
import app.product.session02.model.dto.WishRequest;
import app.product.session02.model.dto.WishResponse;
import app.product.session02.model.entity.Wish;
import app.product.session02.repository.WishRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WishService {

    private final WishRepository wishRepository;

    // Static variable to track the number of wishes used globally
    private static int wishesUsed = 0;
    private static final int MAX_WISHES = 3;

    /**
     * Wish 1: Tech Help - Get a tech career recommendation
     */
    public WishResponse makeTechWish(WishRequest request) {
        log.info("Processing tech wish request: {}", request.getContent());

        // Check if wishes are exhausted
        if (wishesUsed >= MAX_WISHES) {
            Wish wish = new Wish();
            wish.setWishType("TECH_HELP");
            wish.setWishContent(request.getContent());
            wish.setStatus("REJECTED");
            wish.setRejectionReason("Thần đèn đã hết lượt ước! Bạn đã dùng hết 3 điều ước của mình.");
            wish = wishRepository.save(wish);

            throw new NoWishesLeftException("Thần đèn đã hết lượt ước! Bạn đã dùng hết 3 điều ước của mình.");
        }

        // Validate request
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            Wish wish = new Wish();
            wish.setWishType("TECH_HELP");
            wish.setStatus("REJECTED");
            wish.setRejectionReason("Yêu cầu không hợp lệ: Nội dung điều ước không thể trống");
            wishRepository.save(wish);

            throw new InvalidWishException("Yêu cầu không hợp lệ: Nội dung điều ước không thể trống");
        }

        // Process the wish
        Wish wish = new Wish();
        wish.setWishType("TECH_HELP");
        wish.setWishContent(request.getContent());
        wish.setStatus("SUCCESS");

        // Genie's intelligent response based on the wish content
        wish.setWishResult(generateTechAdvice(request.getContent()));

        wish = wishRepository.save(wish);
        wishesUsed++;

        log.info("Tech wish processed successfully. Wishes remaining: {}", MAX_WISHES - wishesUsed);

        return buildWishResponse(wish);
    }

    /**
     * Wish 2: Finance Help - Get a financial advice
     */
    public WishResponse makeFinanceWish(WishRequest request) {
        log.info("Processing finance wish request: {}", request.getContent());

        // Check if wishes are exhausted
        if (wishesUsed >= MAX_WISHES) {
            Wish wish = new Wish();
            wish.setWishType("FINANCE");
            wish.setWishContent(request.getContent());
            wish.setStatus("REJECTED");
            wish.setRejectionReason("Thần đèn đã hết lượt ước! Bạn đã dùng hết 3 điều ước của mình.");
            wish = wishRepository.save(wish);

            throw new NoWishesLeftException("Thần đèn đã hết lượt ước! Bạn đã dùng hết 3 điều ước của mình.");
        }

        // Validate request
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            Wish wish = new Wish();
            wish.setWishType("FINANCE");
            wish.setStatus("REJECTED");
            wish.setRejectionReason("Yêu cầu không hợp lệ: Nội dung điều ước không thể trống");
            wishRepository.save(wish);

            throw new InvalidWishException("Yêu cầu không hợp lệ: Nội dung điều ước không thể trống");
        }

        // Check if the wish is achievable
        if (isWishForbidden(request.getContent())) {
            Wish wish = new Wish();
            wish.setWishType("FINANCE");
            wish.setWishContent(request.getContent());
            wish.setStatus("REJECTED");
            wish.setRejectionReason("Thần đèn không thể giúp bạn trở nên giàu có một cách kỳ diệu. Thay vào đó, tôi có thể giúp bạn lập kế hoạch dự tiết kiệm và đầu tư thông minh!");
            wish = wishRepository.save(wish);

            throw new InvalidWishException("Thần đèn không thể giúp bạn trở nên giàu có một cách kỳ diệu. Thay vào đó, tôi có thể giúp bạn lập kế hoạch tiết kiệm và đầu tư thông minh!");
        }

        // Process the wish
        Wish wish = new Wish();
        wish.setWishType("FINANCE");
        wish.setWishContent(request.getContent());
        wish.setStatus("SUCCESS");
        wish.setWishResult(generateFinanceAdvice(request.getContent()));

        wish = wishRepository.save(wish);
        wishesUsed++;

        log.info("Finance wish processed successfully. Wishes remaining: {}", MAX_WISHES - wishesUsed);

        return buildWishResponse(wish);
    }

    /**
     * Wish 3: Health Help - Get a health tip
     */
    public WishResponse makeHealthWish(WishRequest request) {
        log.info("Processing health wish request: {}", request.getContent());

        // Check if wishes are exhausted
        if (wishesUsed >= MAX_WISHES) {
            Wish wish = new Wish();
            wish.setWishType("HEALTH");
            wish.setWishContent(request.getContent());
            wish.setStatus("REJECTED");
            wish.setRejectionReason("Thần đèn đã hết lượt ước! Bạn đã dùng hết 3 điều ước của mình.");
            wish = wishRepository.save(wish);

            throw new NoWishesLeftException("Thần đèn đã hết lượt ước! Bạn đã dùng hết 3 điều ước của mình.");
        }

        // Validate request
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            Wish wish = new Wish();
            wish.setWishType("HEALTH");
            wish.setStatus("REJECTED");
            wish.setRejectionReason("Yêu cầu không hợp lệ: Nội dung điều ước không thể trống");
            wishRepository.save(wish);

            throw new InvalidWishException("Yêu cầu không hợp lệ: Nội dung điều ước không thể trống");
        }

        // Process the wish
        Wish wish = new Wish();
        wish.setWishType("HEALTH");
        wish.setWishContent(request.getContent());
        wish.setStatus("SUCCESS");
        wish.setWishResult(generateHealthAdvice(request.getContent()));

        wish = wishRepository.save(wish);
        wishesUsed++;

        log.info("Health wish processed successfully. Wishes remaining: {}", MAX_WISHES - wishesUsed);

        return buildWishResponse(wish);
    }

    /**
     * Get wish history
     */
    public List<WishResponse> getWishHistory() {
        log.info("Fetching wish history");
        return wishRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::buildWishResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get remaining wishes count
     */
    public int getRemainingWishes() {
        return Math.max(0, MAX_WISHES - wishesUsed);
    }

    /**
     * Reset wishes (for testing purposes)
     */
    public void resetWishes() {
        wishesUsed = 0;
        log.info("Wishes reset to 0");
    }

    // ===== Private Helper Methods =====

    private WishResponse buildWishResponse(Wish wish) {
        return WishResponse.builder()
                .id(wish.getId())
                .wishType(wish.getWishType())
                .wishContent(wish.getWishContent())
                .wishResult(wish.getWishResult())
                .status(wish.getStatus())
                .rejectionReason(wish.getRejectionReason())
                .createdAt(wish.getCreatedAt())
                .wishesRemaining(getRemainingWishes())
                .build();
    }

    private String generateTechAdvice(String request) {
        String lowerRequest = request.toLowerCase();

        if (lowerRequest.contains("java")) {
            return "🧙 Thần đèn nói: Java là ngôn ngữ mạnh mẽ! Hãy trở thành một Java Developer. Bạn có thể học Spring Boot để xây dựng các ứng dụng web chuyên nghiệp. Mức lương rất cạnh tranh!";
        } else if (lowerRequest.contains("python")) {
            return "🧙 Thần đèn nói: Python là tương lai! Hãy theo đuổi AI/Machine Learning hoặc Data Science. Các công ty tech lớn luôn tìm kiếm Python developers.";
        } else if (lowerRequest.contains("frontend") || lowerRequest.contains("web")) {
            return "🧙 Thần đèn nói: Frontend developing rất được săn đón! Học React, Vue hoặc Angular. Nhu cầu lớn, lương cao, và công việc linh hoạt.";
        } else {
            return "🧙 Thần đèn nói: Bất kỳ lĩnh vực tech nào bạn chọn, hãy học từng bước, xây dựng portfolio, và apply cho các công ty. Sự kiên trì là chìa khóa thành công!";
        }
    }

    private String generateFinanceAdvice(String request) {
        String lowerRequest = request.toLowerCase();

        if (lowerRequest.contains("tiết kiệm") || lowerRequest.contains("save")) {
            return "🧙 Thần đèn nói: Tiết kiệm 20-30% thu nhập hàng tháng. Bắt đầu nhỏ, tăng dần. Lợi nhuận từ tiết kiệm sẽ giúp bạn xây dựng tài sản dài hạn.";
        } else if (lowerRequest.contains("đầu tư") || lowerRequest.contains("invest")) {
            return "🧙 Thần đèn nói: Trước khi đầu tư, hãy học về các công cụ đầu tư (cổ phiếu, trái phiếu, crypto). Đa dạng hóa danh mục để giảm rủi ro. Tìm kiếm sự tư vấn từ các chuyên gia!";
        } else if (lowerRequest.contains("nợ") || lowerRequest.contains("debt")) {
            return "🧙 Thần đèn nói: Trả nợ nhanh nhất có thể, ưu tiên nợ lãi suất cao. Lập kế hoạch thanh toán chi tiết và kiên trì tuân theo nó. Tự do tài chính bắt đầu từ việc không có nợ!";
        } else {
            return "🧙 Thần đèn nói: Quản lý tài chính không phải là kỳ tích. Hãy lập ngân sách, theo dõi chi tiêu, tiết kiệm đều đặn, và đầu tư thông minh. Kiên nhẫn là phương pháp thần kỳ của giàu có!";
        }
    }

    private String generateHealthAdvice(String request) {
        String lowerRequest = request.toLowerCase();

        if (lowerRequest.contains("tập luyện") || lowerRequest.contains("exercise")) {
            return "🧙 Thần đèn nói: Tập luyện 30 phút mỗi ngày. Chọn một hoạt động bạn yêu thích (chạy, yoga, bơi). Tính nhất quán là mẹ của sự thành công trong sức khỏe!";
        } else if (lowerRequest.contains("ăn") || lowerRequest.contains("diet")) {
            return "🧙 Thần đèn nói: Ăn nhiều rau xanh, protein, và cũng vận động. Giảm đồ ngọt và đồ fried. Cơ thể bạn là những gì bạn ăn—hãy chọn khôn ngoan!";
        } else if (lowerRequest.contains("ngủ") || lowerRequest.contains("sleep")) {
            return "🧙 Thần đèn nói: Ngủ 7-9 giờ mỗi đêm. Tạo thói quen ngủ đều đặn, tránh màn hình trước khi ngủ. Giấc ngủ tốt là nền tảng của sức khỏe!";
        } else {
            return "🧙 Thần đèn nói: Sức khỏe thật sự là của cải vĩ đại nhất! Tập luyện đều đặn, ăn uống cân bằng, ngủ sâu, và quản lý căng thẳng. Thường xuyên kiểm tra sức khỏe với bác sĩ!";
        }
    }

    private boolean isWishForbidden(String content) {
        String lowerContent = content.toLowerCase();
        return (lowerContent.contains("giàu") || lowerContent.contains("giàu có") ||
                lowerContent.contains("trở nên giàu")) &&
               (lowerContent.contains("kỳ tích") || lowerContent.contains("kỳ diệu") ||
                lowerContent.contains("ma thuật"));
    }
}

