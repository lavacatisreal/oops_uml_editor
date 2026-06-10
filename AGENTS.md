# UML Editor Project

## 架構說明
- CanvasPanel：畫布，負責滑鼠事件與繪製
- UMLModel：資料層，存放所有 UMLObject
- Handler 介面（Strategy Pattern）：SelectHandler / MoveHandler / CreateObjectHandler / CreateLinkHandler
- BasicObject / CompositeObject / LinkObject（Composite Pattern）

## 編譯與執行
javac -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out view.MainWindow

## 設計原則
- 修改 handler 邏輯須對照 Sequence Diagram 規格
- CompositeObject bounds 計算須涵蓋所有子物件
- 不移除 debug log 以外，不改變公開介面簽名

