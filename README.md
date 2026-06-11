# Oops UML Editor

這是一個以 Java Swing 實作的 UML / Workflow Design 編輯器。主要功能包含建立基本物件、建立連線、選取與框選、群組與解群組、移動、縮放，以及自訂物件 label 樣式。

## 專案架構

專案大致分成三層：

- `view`：Swing 視窗、畫布、對話框與 UI 控制。
- `handler`：滑鼠操作策略，依目前模式處理建立、選取、移動、縮放、連線。
- `model`：UML 物件、連線、群組、port、資料集合與選取狀態。

使用到的主要設計概念：

- Strategy Pattern：`Handler` 與各種 handler 負責不同操作模式。
- Composite Pattern：`CompositeObject` 將多個 `UMLObject` 包成群組物件。
- Polymorphism：`UMLObject` 定義共同操作，子類別各自實作繪圖、命中判斷與 bounds。
- Interface abstraction：`LinkEndpoint` 讓 link 依賴「可提供連線 port 的端點」，而不是依賴 `BasicObject`。

## 編譯與執行

在專案根目錄執行：

```powershell
javac -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out view.MainWindow
```

## 自動化測試

編譯正式程式與測試：

```powershell
javac -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }) test\OORefactorImpactTest.java test\SpecUseCaseTest.java
```

執行 OO 重構影響測試：

```powershell
java -ea -cp out OORefactorImpactTest
```

執行規格書 use case 測試：

```powershell
java -ea -cp out SpecUseCaseTest
```

目前測試結果：

- `OORefactorImpactTest passed`
- `SpecUseCaseTest passed`

## 規格 Use Case 測試對照

`test/SpecUseCaseTest.java` 依照規格書 A-G 測試主要行為：

- Use Case A：建立 Rect / Oval，確認物件類型、位置與預設大小。
- Use Case B：建立 Association / Generalization / Composition link，並測試按下空白處、放開空白處、連到同一物件時不建立 link。
- Use Case C：hover、單選、切換選取、框選、空框選取消選取。
- Use Case D：Group / Ungroup，以及只選一個物件 group、選多個物件 ungroup 的替代情境。
- Use Case E：移動基本物件與 composite，並確認連線位置會跟著端點更新。
- Use Case F：縮放基本物件、反向拖曳與最小尺寸限制、composite 不進入 resize 模式。
- Use Case G：測試 label name 與 fill color 的模型狀態更新；互動式 modal 視窗本身不在 headless 自動測試中點擊。

`test/OORefactorImpactTest.java` 測試近期 OO 重構：

- `isLink()`、`isGroup()`、`isLabelEditable()` 語意方法。
- `LinkEndpoint` 端點抽象。
- 非 `BasicObject` 端點仍可被 `findTopPortAt()` 與 link 使用。
- `CanvasPanel` 透過多型呼叫 `drawPorts()`。

## Java 檔案功能說明

### handler

`src/handler/Handler.java`  
滑鼠操作策略介面。定義 `mousePressed`、`mouseReleased`、`mouseDragged`、`mouseMoved`，讓畫布能把事件交給目前模式的 handler。

`src/handler/CreateObjectHandler.java`  
建立基本物件的抽象 handler。提供預設寬高 `100 x 60`，並透過 `createAt()` 將新物件加入 `UMLModel`。

`src/handler/CreateRectHandler.java`  
建立 `RectangleObject` 的 handler，實作 `createObject()`。

`src/handler/CreateOvalHandler.java`  
建立 `OvalObject` 的 handler，實作 `createObject()`。

`src/handler/CreateLinkHandler.java`  
建立連線的抽象 handler。按下時記錄來源 `LinkEndpoint` 與 port，放開時若目標為另一個端點，就建立對應 `LinkObject`。

`src/handler/CreateAssociationHandler.java`  
建立 `AssociationLink` 的 handler。

`src/handler/CreateGeneralizationHandler.java`  
建立 `GeneralizationLink` 的 handler。

`src/handler/CreateCompositionHandler.java`  
建立 `CompositionLink` 的 handler。

`src/handler/SelectHandler.java`  
select 模式的主要 handler。負責 hover、單選、框選、移動與縮放操作的分派。

`src/handler/SelectOperation.java`  
select 模式下的操作基底類別。提供拖曳、放開、框選矩形、resize 狀態等預設 no-op 行為。

`src/handler/MoveOperation.java`  
拖曽物件時使用。根據滑鼠位移呼叫目標物件的 `move()`。

`src/handler/ResizeOperation.java`  
拖曳基本物件 port 時使用。根據固定 anchor 與目前滑鼠位置重新計算物件大小。

`src/handler/MarqueeSelectionOperation.java`  
框選操作。拖曳時產生選取矩形，放開時選取完全落在矩形內的物件。

### model

`src/model/UMLObject.java`  
所有 UML 物件的抽象父類別。保存位置、大小、深度、選取狀態、hover 狀態、label 與填色；定義 `draw()`、`contains()`、`getBounds()` 等抽象方法。

`src/model/BasicObject.java`  
Rect / Oval 的共同父類別。管理 ports、label 置中繪製、port 繪製、resize 計算，並實作 `Resizable` 與 `LinkEndpoint`。

`src/model/RectangleObject.java`  
矩形基本物件。定義 8 個 ports、矩形繪製、矩形命中判斷，以及各 port 對水平/垂直縮放的影響。

`src/model/OvalObject.java`  
橢圓基本物件。定義 4 個 ports、橢圓繪製、橢圓命中判斷，以及各 port 對水平/垂直縮放的影響。

`src/model/CompositeObject.java`  
群組物件。保存多個 `UMLObject` children，繪製所有子物件，bounds 由所有子物件共同計算，移動時會移動全部 children。

`src/model/UMLModel.java`  
資料層。保存所有 `UMLObject`，提供新增、依深度取得物件、hit testing、port hit testing、選取清除、hover 清除、group / ungroup、bring to front 等操作。

`src/model/Port.java`  
連線與 resize 使用的 port。保存 index 與座標，提供命中判斷與繪製。

`src/model/PortConnectable.java`  
可提供 port 的介面。目前主要保留給 resize 相關抽象使用。

`src/model/Resizable.java`  
可縮放物件介面。定義 `resizeByAnchor()` 與 `getAnchorIndex()`，目前由 `BasicObject` 實作。

`src/model/LinkEndpoint.java`  
連線端點抽象。定義 `getPortAt()` 與 `getPort()`，讓 link 只依賴「能提供 port 的端點」。

### model/link

`src/model/link/LinkObject.java`  
所有連線物件的抽象父類別。保存 source / target `LinkEndpoint` 與 port index，負責共同線段繪製、命中判斷、bounds 計算，子類別只需實作箭頭樣式。

`src/model/link/AssociationLink.java`  
Association link。繪製一般箭頭線。

`src/model/link/GeneralizationLink.java`  
Generalization link。於終點繪製空心三角箭頭。

`src/model/link/CompositionLink.java`  
Composition link。於終點繪製實心菱形箭頭。

### view

`src/view/CanvasPanel.java`  
主要畫布。負責繪製所有模型物件、ports、框選矩形，並把滑鼠事件委派給目前的 `Handler`。

`src/view/MainWindow.java`  
主視窗。建立 toolbar buttons、menu、canvas，並設定各按鈕對應的 handler。程式進入點為 `main()`。

`src/view/ObjectCreationController.java`  
處理 Rect / Oval 按鈕的按住拖曳建立流程。按下按鈕時暫時切換到建立模式，滑鼠放開在 canvas 內時建立物件，再回復原本模式。

`src/view/LabelDialog.java`  
自訂 label 的 modal 對話框。可編輯 label name 與填色，按 OK 寫回目標 `UMLObject`，Cancel 不更新。

### test

`test/OORefactorImpactTest.java`  
針對 OO 重構影響面的自動化測試，包含語意方法、`LinkEndpoint` 抽象、link 行為與畫布多型繪製。

`test/SpecUseCaseTest.java`  
依規格書 A-G use cases 撰寫的自動化測試，涵蓋建立、連線、選取、群組、移動、縮放與 label 狀態。

