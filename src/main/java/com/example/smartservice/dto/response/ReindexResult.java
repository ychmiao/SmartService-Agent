// 记录本轮重建处理的文件数、分块数和版本。
package com.example.smartservice.dto.response;

public record ReindexResult(int files, int chunks, String version) {}
