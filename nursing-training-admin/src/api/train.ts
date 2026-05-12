import http from './index'
import type { ApiResponse, PageResult } from './types'

export interface TrainCategory { id: number; parentId: number; name: string; icon: string; description: string; sortOrder: number; status: number; children?: TrainCategory[] }
export interface TrainTag { id: number; tagName: string; color: string; createTime: string }
export interface TrainArticle { id: number; categoryId: number; title: string; summary: string; coverImage: string; content: string; contentUrl: string; source: string; author: string; viewCount: number; likeCount: number; learnCount: number; isTop: number; isRecommend: number; status: number; publishTime: string; createTime: string }

// Category
export function getCategoryTree() { return http.get<ApiResponse<TrainCategory[]>>('/api/v1/train/category/tree') }
export function createCategory(data: Record<string, unknown>) { return http.post('/api/v1/train/category', data) }
export function updateCategory(id: number, data: Record<string, unknown>) { return http.put(`/api/v1/train/category/${id}`, data) }
export function deleteCategory(id: number) { return http.delete(`/api/v1/train/category/${id}`) }

// Tag
export function getTagPage(params: Record<string, unknown>) { return http.get<ApiResponse<PageResult<TrainTag>>>('/api/v1/train/tag/page', { params }) }
export function getAllTags() { return http.get<ApiResponse<TrainTag[]>>('/api/v1/train/tag/all') }
export function createTag(data: Record<string, unknown>) { return http.post('/api/v1/train/tag', data) }
export function updateTag(id: number, data: Record<string, unknown>) { return http.put(`/api/v1/train/tag/${id}`, data) }
export function deleteTag(id: number) { return http.delete(`/api/v1/train/tag/${id}`) }

// Article
export function getArticlePage(params: Record<string, unknown>) { return http.get<ApiResponse<PageResult<TrainArticle>>>('/api/v1/train/article/page', { params }) }
export function getArticleDetail(id: number) { return http.get<ApiResponse<TrainArticle>>(`/api/v1/train/article/${id}`) }
export function createArticle(data: Record<string, unknown>) { return http.post('/api/v1/train/article', data) }
export function updateArticle(id: number, data: Record<string, unknown>) { return http.put(`/api/v1/train/article/${id}`, data) }
export function deleteArticle(id: number) { return http.delete(`/api/v1/train/article/${id}`) }
export function publishArticle(id: number) { return http.put(`/api/v1/train/article/${id}/publish`) }
export function getArticleTags(id: number) { return http.get<ApiResponse<number[]>>(`/api/v1/train/article/${id}/tags`) }
export function saveArticleTags(id: number, tagIds: number[]) { return http.put(`/api/v1/train/article/${id}/tags`, tagIds) }

// Video
export interface TrainVideo { id: number; categoryId: number; title: string; summary: string; coverImage: string; videoUrl: string; videoType: string; duration: number; fileSize: number; source: string; viewCount: number; likeCount: number; learnCount: number; isTop: number; isRecommend: number; status: number; publishTime: string; createTime: string }
export function getVideoPage(params: Record<string, unknown>) { return http.get<ApiResponse<PageResult<TrainVideo>>>('/api/v1/train/video/page', { params }) }
export function getVideoDetail(id: number) { return http.get<ApiResponse<TrainVideo>>(`/api/v1/train/video/${id}`) }
export function createVideo(data: Record<string, unknown>) { return http.post('/api/v1/train/video', data) }
export function updateVideo(id: number, data: Record<string, unknown>) { return http.put(`/api/v1/train/video/${id}`, data) }
export function deleteVideo(id: number) { return http.delete(`/api/v1/train/video/${id}`) }
export function publishVideo(id: number) { return http.put(`/api/v1/train/video/${id}/publish`) }
export function getVideoTags(id: number) { return http.get<ApiResponse<number[]>>(`/api/v1/train/video/${id}/tags`) }
export function saveVideoTags(id: number, tagIds: number[]) { return http.put(`/api/v1/train/video/${id}/tags`, tagIds) }

// PPT
export interface TrainPpt { id: number; categoryId: number; title: string; summary: string; coverImage: string; fileUrl: string; fileType: string; fileSize: number; pageCount: number; source: string; viewCount: number; likeCount: number; learnCount: number; isTop: number; isRecommend: number; status: number; publishTime: string; createTime: string }
export function getPptPage(params: Record<string, unknown>) { return http.get<ApiResponse<PageResult<TrainPpt>>>('/api/v1/train/ppt/page', { params }) }
export function getPptDetail(id: number) { return http.get<ApiResponse<TrainPpt>>(`/api/v1/train/ppt/${id}`) }
export function createPpt(data: Record<string, unknown>) { return http.post('/api/v1/train/ppt', data) }
export function updatePpt(id: number, data: Record<string, unknown>) { return http.put(`/api/v1/train/ppt/${id}`, data) }
export function deletePpt(id: number) { return http.delete(`/api/v1/train/ppt/${id}`) }
export function publishPpt(id: number) { return http.put(`/api/v1/train/ppt/${id}/publish`) }
export function getPptTags(id: number) { return http.get<ApiResponse<number[]>>(`/api/v1/train/ppt/${id}/tags`) }
export function savePptTags(id: number, tagIds: number[]) { return http.put(`/api/v1/train/ppt/${id}/tags`, tagIds) }

// Learning Record
export interface TrainLearningRecord { id: number; userId: number; contentType: number; contentId: number; contentTitle?: string; status: number; progress: number; watchedSeconds: number; startTime: string; completeTime: string; createTime: string }
export function getLearningPage(params: Record<string, unknown>) { return http.get<ApiResponse<PageResult<TrainLearningRecord>>>('/api/v1/train/learning/page', { params }) }
export function getLearningStatus(contentType: number, contentId: number) { return http.get<ApiResponse<TrainLearningRecord>>('/api/v1/train/learning/status', { params: { contentType, contentId } }) }
export function startLearning(contentType: number, contentId: number) { return http.post<ApiResponse<TrainLearningRecord>>('/api/v1/train/learning/start', { contentType, contentId }) }
export function completeLearning(contentType: number, contentId: number) { return http.post('/api/v1/train/learning/complete', { contentType, contentId }) }

// Favorite
export function toggleFavorite(contentType: number, contentId: number) { return http.post<ApiResponse<{ favorited: boolean }>>('/api/favorite/toggle', { contentType, contentId }) }
export function getFavoriteStatus(contentType: number, contentId: number) { return http.get<ApiResponse<{ favorited: boolean }>>('/api/favorite/status', { params: { contentType, contentId } }) }

// Dashboard
// Bilibili
export function searchBilibili(keyword: string, page = 1) { return http.get<ApiResponse<BilibiliVideo[]>>('/api/bilibili/search', { params: { keyword, page } }) }
export interface BilibiliVideo { bvid: string; title: string; description: string; pic: string; duration: string; view: number; author: string; url: string }

export function getDashboardStats() { return http.get<ApiResponse<Record<string, number>>>('/api/v1/dashboard/stats') }
export function getDashboardTrend() { return http.get<ApiResponse<TrendItem[]>>('/api/v1/dashboard/trend') }
export interface TrendItem { date: string; count: number }
export function getUserSimple() { return http.get<ApiResponse<UserSimple[]>>('/api/v1/sys/user/simple') }
export interface UserSimple { id: number; username: string; nickname: string }
export function getCategoryStats() { return http.get<ApiResponse<CategoryStat[]>>('/api/v1/train/category/stats') }
export function getTagStats() { return http.get<ApiResponse<TagStat[]>>('/api/v1/train/tag/stats') }
export function getLearningDashboard(params?: Record<string, unknown>) { return http.get<ApiResponse<LearningDashboard>>('/api/v1/dashboard/learning', { params }) }
export function getFavoriteDetail() { return http.get<ApiResponse<FavoriteItem[]>>('/api/favorite/detail') }
export function getProfile() { return http.get<ApiResponse<UserProfile>>('/api/v1/auth/profile') }
export function updateProfile(data: Record<string, string>) { return http.put('/api/v1/auth/profile', data) }
export function changePassword(data: Record<string, string>) { return http.put('/api/v1/auth/password', data) }

export interface FavoriteItem { id: number; contentType: number; contentId: number; title: string; type: string; status: number; progress: number }
export interface UserProfile { id: number; username: string; nickname: string; email: string; phone: string; avatar: string; level: string; department: string; createTime: string; roles: string[] }
export function uploadAvatar(file: File) { const fd = new FormData(); fd.append('file', file); return http.post<ApiResponse<string>>('/api/v1/auth/avatar', fd, { headers: { 'Content-Type': 'multipart/form-data' } }) }

export interface CategoryStat { id: number; name: string; parentId: number; total: number; completed: number }
export interface TagStat { id: number; tagName: string; color: string; total: number; completed: number }
export interface LearningDashboard {
  required: LearningItem[]
  n0: LearningItem[]
  n1: LearningItem[]
  n2: LearningItem[]
  summary: { total: number; completed: number; totalSeconds: number; userCount?: number }
}
export interface LearningItem { id: number; title: string; type: string; contentType: number; categoryId: number; duration: number; status: number; progress: number; watchedSeconds: number; learnerCount?: number; completedCount?: number }
