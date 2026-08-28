2026-08-28T10:39:03.184+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] c.r.th.controller.DocumentController     : [DocumentController] POST /api/documents/upload - file='Rikkeisoft_SoTayNhanVien_2026.pdf', size=71752
2026-08-28T10:39:03.185+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] com.rikkei.th.service.IngestService      : [IngestService] Starting ingestion for file='Rikkeisoft_SoTayNhanVien_2026.pdf'
2026-08-28T10:39:03.906+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.ai.reader.pdf.PagePdfDocumentReader  : Processing PDF page: 1
2026-08-28T10:39:03.961+07:00  WARN 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.a.pdfbox.pdmodel.font.PDFontFactory    : Try to fix different descendant font types for font MOZGED+Nimbus-Sans-Bold
2026-08-28T10:39:04.444+07:00  WARN 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.a.pdfbox.pdmodel.font.PDFontFactory    : Try to fix different descendant font types for font FJMMMM+TeX-Gyre-Heros-Bold
2026-08-28T10:39:04.451+07:00  WARN 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.a.pdfbox.pdmodel.font.PDFontFactory    : Try to fix different descendant font types for font SUUEDC+Nimbus-Sans-Italic
2026-08-28T10:39:04.455+07:00  WARN 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.a.pdfbox.pdmodel.font.PDFontFactory    : Try to fix different descendant font types for font NOKQLG+TeX-Gyre-Heros-Italic
2026-08-28T10:39:04.465+07:00  WARN 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.a.pdfbox.pdmodel.font.PDFontFactory    : Try to fix different descendant font types for font OHXVFK+Nimbus-Sans
2026-08-28T10:39:04.469+07:00  WARN 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.a.pdfbox.pdmodel.font.PDFontFactory    : Try to fix different descendant font types for font JSJOVC+TeX-Gyre-Heros
2026-08-28T10:39:04.527+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.ai.reader.pdf.PagePdfDocumentReader  : Processing PDF page: 2
2026-08-28T10:39:04.567+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.ai.reader.pdf.PagePdfDocumentReader  : Processing PDF page: 3
2026-08-28T10:39:04.614+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.ai.reader.pdf.PagePdfDocumentReader  : Processing PDF page: 4
2026-08-28T10:39:04.634+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.ai.reader.pdf.PagePdfDocumentReader  : Processing PDF page: 5
2026-08-28T10:39:04.647+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.ai.reader.pdf.PagePdfDocumentReader  : Processing PDF page: 6
2026-08-28T10:39:04.672+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.ai.reader.pdf.PagePdfDocumentReader  : Processing PDF page: 7
2026-08-28T10:39:04.697+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.ai.reader.pdf.PagePdfDocumentReader  : Processing PDF page: 8
2026-08-28T10:39:04.737+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.ai.reader.pdf.PagePdfDocumentReader  : Processed total 8 pages
2026-08-28T10:39:04.737+07:00 DEBUG 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] com.rikkei.th.service.IngestService      : [IngestService] PDF reader produced 8 page document(s)
2026-08-28T10:39:04.805+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.a.transformer.splitter.TextSplitter  : Splitting up document into 2 chunks.
2026-08-28T10:39:04.822+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.a.transformer.splitter.TextSplitter  : Splitting up document into 2 chunks.
2026-08-28T10:39:04.833+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.a.transformer.splitter.TextSplitter  : Splitting up document into 2 chunks.
2026-08-28T10:39:04.854+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.a.transformer.splitter.TextSplitter  : Splitting up document into 2 chunks.
2026-08-28T10:39:04.869+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.a.transformer.splitter.TextSplitter  : Splitting up document into 2 chunks.
2026-08-28T10:39:04.901+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] o.s.a.transformer.splitter.TextSplitter  : Splitting up document into 2 chunks.
2026-08-28T10:39:04.902+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] com.rikkei.th.service.IngestService      : [IngestService] Split 'Rikkeisoft_SoTayNhanVien_2026.pdf' into 14 chunk(s)
2026-08-28T10:39:11.423+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] com.rikkei.th.service.IngestService      : [IngestService] Added 14 chunk(s) to VectorStore
2026-08-28T10:39:12.080+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] com.rikkei.th.service.DocumentService    : [DocumentService] Saved document metadata: id=1, fileName='Rikkeisoft_SoTayNhanVien_2026.pdf'
2026-08-28T10:39:12.217+07:00  INFO 17664 --- [rikkei-internal-ai-assistant] [nio-8080-exec-1] com.rikkei.th.service.IngestService      : [IngestService] Ingestion complete: docId=1, fileName='Rikkeisoft_SoTayNhanVien_2026.pdf'