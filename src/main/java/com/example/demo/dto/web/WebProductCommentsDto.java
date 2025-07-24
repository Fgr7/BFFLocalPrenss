package com.example.demo.dto.web;

import com.example.demo.dto.CommentDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class WebProductCommentsDto {
    @JsonProperty("productId")
    private String productId;
    
    @JsonProperty("productName")
    private String productName;
    
    @JsonProperty("productImage")
    private String productImage;
    
    @JsonProperty("comments")
    private List<CommentDto> comments;
    
    @JsonProperty("totalComments")
    private Long totalComments;
    
    @JsonProperty("averageRating")
    private Double averageRating;
    
    @JsonProperty("ratingDistribution")
    private RatingDistributionDto ratingDistribution;
    
    @JsonProperty("pagination")
    private CommentPaginationDto pagination;

    // Constructors
    public WebProductCommentsDto() {}

    public WebProductCommentsDto(String productId, String productName, String productImage, 
                                List<CommentDto> comments, Long totalComments, Double averageRating,
                                RatingDistributionDto ratingDistribution, CommentPaginationDto pagination) {
        this.productId = productId;
        this.productName = productName;
        this.productImage = productImage;
        this.comments = comments;
        this.totalComments = totalComments;
        this.averageRating = averageRating;
        this.ratingDistribution = ratingDistribution;
        this.pagination = pagination;
    }

    // Getters and Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public List<CommentDto> getComments() {
        return comments;
    }

    public void setComments(List<CommentDto> comments) {
        this.comments = comments;
    }

    public Long getTotalComments() {
        return totalComments;
    }

    public void setTotalComments(Long totalComments) {
        this.totalComments = totalComments;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public RatingDistributionDto getRatingDistribution() {
        return ratingDistribution;
    }

    public void setRatingDistribution(RatingDistributionDto ratingDistribution) {
        this.ratingDistribution = ratingDistribution;
    }

    public CommentPaginationDto getPagination() {
        return pagination;
    }

    public void setPagination(CommentPaginationDto pagination) {
        this.pagination = pagination;
    }

    // Inner classes for better structure
    public static class RatingDistributionDto {
        @JsonProperty("fiveStars")
        private Integer fiveStars;
        
        @JsonProperty("fourStars")
        private Integer fourStars;
        
        @JsonProperty("threeStars")
        private Integer threeStars;
        
        @JsonProperty("twoStars")
        private Integer twoStars;
        
        @JsonProperty("oneStar")
        private Integer oneStar;

        public RatingDistributionDto() {}

        public RatingDistributionDto(Integer fiveStars, Integer fourStars, Integer threeStars, 
                                   Integer twoStars, Integer oneStar) {
            this.fiveStars = fiveStars;
            this.fourStars = fourStars;
            this.threeStars = threeStars;
            this.twoStars = twoStars;
            this.oneStar = oneStar;
        }

        // Getters and Setters
        public Integer getFiveStars() {
            return fiveStars;
        }

        public void setFiveStars(Integer fiveStars) {
            this.fiveStars = fiveStars;
        }

        public Integer getFourStars() {
            return fourStars;
        }

        public void setFourStars(Integer fourStars) {
            this.fourStars = fourStars;
        }

        public Integer getThreeStars() {
            return threeStars;
        }

        public void setThreeStars(Integer threeStars) {
            this.threeStars = threeStars;
        }

        public Integer getTwoStars() {
            return twoStars;
        }

        public void setTwoStars(Integer twoStars) {
            this.twoStars = twoStars;
        }

        public Integer getOneStar() {
            return oneStar;
        }

        public void setOneStar(Integer oneStar) {
            this.oneStar = oneStar;
        }
    }

    public static class CommentPaginationDto {
        @JsonProperty("currentPage")
        private Integer currentPage;
        
        @JsonProperty("totalPages")
        private Integer totalPages;
        
        @JsonProperty("pageSize")
        private Integer pageSize;
        
        @JsonProperty("totalElements")
        private Long totalElements;
        
        @JsonProperty("hasNext")
        private Boolean hasNext;
        
        @JsonProperty("hasPrevious")
        private Boolean hasPrevious;

        public CommentPaginationDto() {}

        public CommentPaginationDto(Integer currentPage, Integer totalPages, Integer pageSize, 
                                   Long totalElements, Boolean hasNext, Boolean hasPrevious) {
            this.currentPage = currentPage;
            this.totalPages = totalPages;
            this.pageSize = pageSize;
            this.totalElements = totalElements;
            this.hasNext = hasNext;
            this.hasPrevious = hasPrevious;
        }

        // Getters and Setters
        public Integer getCurrentPage() {
            return currentPage;
        }

        public void setCurrentPage(Integer currentPage) {
            this.currentPage = currentPage;
        }

        public Integer getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(Integer totalPages) {
            this.totalPages = totalPages;
        }

        public Integer getPageSize() {
            return pageSize;
        }

        public void setPageSize(Integer pageSize) {
            this.pageSize = pageSize;
        }

        public Long getTotalElements() {
            return totalElements;
        }

        public void setTotalElements(Long totalElements) {
            this.totalElements = totalElements;
        }

        public Boolean getHasNext() {
            return hasNext;
        }

        public void setHasNext(Boolean hasNext) {
            this.hasNext = hasNext;
        }

        public Boolean getHasPrevious() {
            return hasPrevious;
        }

        public void setHasPrevious(Boolean hasPrevious) {
            this.hasPrevious = hasPrevious;
        }
    }
}
