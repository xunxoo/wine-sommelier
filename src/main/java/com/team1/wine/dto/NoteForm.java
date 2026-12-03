package com.team1.wine.dto;

import java.util.ArrayList;
import java.util.List;

public class NoteForm {

    private Long wineId;
    private Integer sweetness = 3;
    private Integer acidity = 3;
    private Integer body = 3;
    private Integer tannin = 3;
    // 별점은 기본값 없이 직접 선택
    private Integer rating;
    private String comment;
    // 작성 시에만 사용, 1개 이상 필수
    private List<Long> aromaIds = new ArrayList<>();

    // 문제가 없으면 null, 있으면 화면에 보여줄 오류 문구
    public String validate(boolean requireAroma) {
        if (wineId == null) {
            return "와인 정보가 없습니다.";
        }
        if (rating == null) {
            return "별점을 선택해 주세요.";
        }
        if (!inRange(sweetness) || !inRange(acidity) || !inRange(body) || !inRange(tannin) || !inRange(rating)) {
            return "당도·산미·바디감·탄닌·별점은 1~5 사이로 입력해 주세요.";
        }
        if (comment != null && comment.length() > 500) {
            return "한줄평은 500자 이내로 입력해 주세요.";
        }
        if (requireAroma && (aromaIds == null || aromaIds.isEmpty())) {
            return "향을 1개 이상 선택해 주세요.";
        }
        return null;
    }

    private static boolean inRange(Integer v) {
        return v != null && v >= 1 && v <= 5;
    }

    public Long getWineId() { return wineId; }
    public void setWineId(Long wineId) { this.wineId = wineId; }
    public Integer getSweetness() { return sweetness; }
    public void setSweetness(Integer sweetness) { this.sweetness = sweetness; }
    public Integer getAcidity() { return acidity; }
    public void setAcidity(Integer acidity) { this.acidity = acidity; }
    public Integer getBody() { return body; }
    public void setBody(Integer body) { this.body = body; }
    public Integer getTannin() { return tannin; }
    public void setTannin(Integer tannin) { this.tannin = tannin; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public List<Long> getAromaIds() { return aromaIds; }
    public void setAromaIds(List<Long> aromaIds) { this.aromaIds = aromaIds; }
}
