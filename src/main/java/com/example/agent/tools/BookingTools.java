package com.example.agent.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class BookingTools {

    private static final Logger log = LoggerFactory.getLogger(BookingTools.class);

    // -----------------------------------------------------------------------
    // Dữ liệu giả lập (Mock Data) — trong thực tế sẽ gọi tới Database/API
    // -----------------------------------------------------------------------

    /**
     * Bảng giá phòng (VNĐ/đêm)
     * Key: loại phòng (case-insensitive)
     * Value: giá mỗi đêm
     */
    private static final Map<String, Long> ROOM_PRICES = Map.of(
            "standard",  800_000L,   // 800.000 VNĐ/đêm
            "deluxe",  1_500_000L,   // 1.500.000 VNĐ/đêm
            "suite",   3_000_000L    // 3.000.000 VNĐ/đêm
    );

    /**
     * Số phòng còn trống theo loại (mock data tĩnh cho demo)
     */
    private static final Map<String, Integer> ROOM_AVAILABILITY = Map.of(
            "standard", 5,
            "deluxe",   3,
            "suite",    1
    );

    // =======================================================================
    // TOOL 1: Kiểm tra phòng trống
    // =======================================================================
    @Tool(description = """
            Kiểm tra số lượng phòng còn trống tại khách sạn Rikkei Hotel theo loại phòng và ngày check-in.
            Gọi tool này khi khách hàng hỏi về tình trạng phòng trống, muốn đặt phòng, hoặc hỏi có phòng không.
            Loại phòng hỗ trợ: Standard (phòng tiêu chuẩn), Deluxe (phòng cao cấp), Suite (phòng hạng nhất).
            Tham số date cần ở định dạng YYYY-MM-DD.
            """)
    public String getRoomAvailability(
            @ToolParam(description = "Loại phòng cần kiểm tra: Standard, Deluxe, hoặc Suite")
            String roomType,

            @ToolParam(description = "Ngày check-in cần kiểm tra, định dạng YYYY-MM-DD. Nếu user nói 'ngày mai' hãy tính từ ngày hiện tại.")
            String date) {

        // Log để giảng viên/sinh viên thấy tool đang được gọi
        log.info("[FUNCTION CALLING] LLM đã gọi getRoomAvailability(roomType='{}', date='{}')", roomType, date);

        if (roomType == null || roomType.trim().isEmpty()) {
            String result = "Vui lòng cung cấp loại phòng cần kiểm tra (Standard, Deluxe, hoặc Suite).";
            log.info("[FUNCTION CALLING] getRoomAvailability trả về: {}", result);
            return result;
        }

        if (date == null || date.trim().isEmpty()) {
            String result = "Vui lòng cung cấp ngày check-in cần kiểm tra (định dạng YYYY-MM-DD).";
            log.info("[FUNCTION CALLING] getRoomAvailability trả về: {}", result);
            return result;
        }

        // Chuẩn hóa input (lowercase để so sánh không phân biệt hoa/thường)
        String normalizedRoomType = roomType.toLowerCase().trim();

        // Kiểm tra loại phòng có hợp lệ không
        if (!ROOM_AVAILABILITY.containsKey(normalizedRoomType)) {
            String result = String.format(
                    "Khách sạn Rikkei Hotel không có loại phòng '%s'. " +
                    "Các loại phòng hiện có: Standard, Deluxe, Suite.",
                    roomType
            );
            log.info("[FUNCTION CALLING] getRoomAvailability trả về: {}", result);
            return result;
        }

        // Lấy số phòng trống
        int availableRooms = ROOM_AVAILABILITY.get(normalizedRoomType);
        long pricePerNight = ROOM_PRICES.get(normalizedRoomType);

        // Tạo kết quả trả về cho LLM
        // LLM sẽ đọc chuỗi này để tổng hợp câu trả lời cho user
        String result;
        if (availableRooms == 0) {
            result = String.format(
                    "Rất tiếc! Phòng %s ngày %s đã HẾT PHÒNG. " +
                    "Vui lòng chọn ngày khác hoặc loại phòng khác.",
                    roomType, date
            );
        } else {
            result = String.format(
                    "Phòng %s ngày %s: còn %d phòng trống. " +
                    "Giá: %,d VNĐ/đêm.",
                    roomType, date, availableRooms, pricePerNight
            );
        }

        log.info("[FUNCTION CALLING] getRoomAvailability trả về: {}", result);
        return result;
    }

    // =======================================================================
    // TOOL 2: Tính tổng tiền
    // =======================================================================
    @Tool(description = """
            Tính tổng chi phí đặt phòng khách sạn Rikkei Hotel dựa trên loại phòng, số đêm, và số lượng phòng.
            Gọi tool này khi khách hàng muốn biết tổng tiền, chi phí, hoặc muốn tính giá cho đơn đặt phòng.
            Loại phòng hỗ trợ: Standard (800.000đ/đêm), Deluxe (1.500.000đ/đêm), Suite (3.000.000đ/đêm).
            """)
    public String calculateTotalPrice(
            @ToolParam(description = "Loại phòng: Standard, Deluxe, hoặc Suite")
            String roomType,

            @ToolParam(description = "Số đêm ở lại, ví dụ: 2 (phải là số nguyên dương)")
            int nights,

            @ToolParam(description = "Số lượng phòng cần đặt, ví dụ: 1 (phải là số nguyên dương)")
            int quantity) {

        log.info("[FUNCTION CALLING] LLM đã gọi calculateTotalPrice(roomType='{}', nights={}, quantity={})",
                roomType, nights, quantity);

        if (roomType == null || roomType.trim().isEmpty()) {
            return "Vui lòng cung cấp loại phòng để tính tổng chi phí (Standard, Deluxe, hoặc Suite).";
        }

        // Validate input
        if (nights <= 0 || quantity <= 0) {
            return "Số đêm và số lượng phòng phải là số nguyên dương (>= 1).";
        }

        // Chuẩn hóa roomType
        String normalizedRoomType = roomType.toLowerCase().trim();

        // Kiểm tra loại phòng hợp lệ
        if (!ROOM_PRICES.containsKey(normalizedRoomType)) {
            return String.format(
                    "Không tìm thấy loại phòng '%s'. Vui lòng chọn: Standard, Deluxe, hoặc Suite.",
                    roomType
            );
        }

        // Tính toán chi phí
        long pricePerNight = ROOM_PRICES.get(normalizedRoomType);
        long totalPrice = pricePerNight * nights * quantity;

        // Phí dịch vụ 10% (VAT)
        long serviceFee = (long) (totalPrice * 0.1);
        long grandTotal = totalPrice + serviceFee;

        // Trả về chi tiết hóa đơn cho LLM đọc
        String result = String.format("""
                === CHI TIẾT HÓA ĐƠN DỰ KIẾN ===
                Loại phòng  : %s
                Số phòng    : %d phòng
                Số đêm      : %d đêm
                Đơn giá     : %,d VNĐ/đêm/phòng
                Tiền phòng  : %,d VNĐ
                Phí dịch vụ : %,d VNĐ (10%% VAT)
                TỔNG CỘNG   : %,d VNĐ
                =================================""",
                roomType, quantity, nights,
                pricePerNight, totalPrice, serviceFee, grandTotal
        );

        log.info("[FUNCTION CALLING] calculateTotalPrice trả về:\n{}", result);
        return result;
    }
}
