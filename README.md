# HKTVmall FAQ Crawler

本專案爬取 [HKTVmall 常見問題](https://sites.google.com/view/hktv-merc-faq/hktvmall-常見問題搜尋器) 的 FAQ 網頁內容，取得所有 FAQ 網頁的 URL，並將每個 HTML 頁面轉換為 Markdown 檔案。

---

## 🧩 功能總覽

| 模組名稱                       | 功能說明                                                                                |
| -------------------------- |-------------------------------------------------------------------------------------|
| `CollectUrlUseCase`        | 從 HKTVmall FAQ 首頁開始爬取網站，依照深度最多抓取到第 3 層，並收集所有有效的 FAQ 頁面 URL。                         |
| `CollectUrlCacheUseCase`   | 避免每次啟動專案都重新爬取所有連結。<br/>我們先檢查 local 是否有爬取過的 URL 清單，存在且非emptyList，就直接載入該檔案；否則重新爬取並快取結果。 |
| `ConvertToMarkdownUseCase` | 讀取 local 所有 HTML 檔案，將它轉換為 Markdown，並存到 local。                                       |
| `ParsePageUseCase`         | 解析單一 HTML 頁面內容。                                |


