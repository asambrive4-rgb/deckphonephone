 # DESIGN_GUIDELINES.md

DeckDeckDeck Android Native MVP의 화면, 색상, 카드, 상호작용 디자인 기준을 정의한다.
WPF 데스크톱 앱(`deckdeckdeck`)의 시그니처 비주얼 시스템인 **'Bibata-Warm-Ivory' (Warm Beige & 2.5dp Bold Black Border)** 단일 라이트 테마를 표준으로 채택한다.

제품 요구사항은 `docs/PRD.md`를 기준으로 하고, 디자인 관련 판단은 이 문서를 우선 확인한다.

---

## 0. 용어 정의

이 문서에서 `카드`라는 말은 기본적으로 사용자가 저장한 실행 항목인 `액션 카드`를 뜻한다.
카드 모양을 가진 다른 UI와 헷갈릴 수 있으므로, 아래 용어를 구분해서 쓴다.

| 용어 | 의미 | 탭 동작 |
|---|---|---|
| 액션 카드 | 문구 복사, 웹사이트 열기처럼 저장된 실행 항목 | 저장된 액션 실행 |
| 카테고리 카드 | 액션 카드를 묶는 카테고리를 카드 모양으로 보여주는 항목 | 해당 카테고리의 액션 카드 목록으로 이동 |
| 빈 슬롯 | 새 액션 카드나 카테고리를 추가하기 위해 비워 둔 자리 | 생성 흐름 시작 |
| 카드형 항목 | 액션 카드, 카테고리 카드, 빈 슬롯을 함께 부를 때 쓰는 디자인 용어 | 항목 역할에 따라 다름 |
| 카드 Surface | 둥근 사각형(18dp), 2.5dp 볼드 블랙 테두리, 미세한 elevation을 갖는 촉각적(Tactile) 키캡 스타일 | 자체 동작 없음 |

일반 컨테이너는 `카드`라고 부르지 않는다.
오버레이의 바깥 틀은 `오버레이 패널`, 입력 UI는 `입력 영역`, 하단 임시 화면은 `시트`라고 부른다.

---

## 1. 디자인 방향: Bibata-Warm-Ivory

### 1.1 시각 방향

데스크톱 앱과 100% 일치하는 조약돌(Tactile) 키캡 감성을 모바일 화면에 구현한다.
차분하고 맑은 웜 베이지 바탕 위에 묵직한 2.5dp 볼드 블랙 테두리와 18dp 코너 곡률을 적용하여 또렷한 물리적 버튼감을 제공한다.

핵심 키워드:

```text
Bibata Warm Ivory
Tactile Pebble Keycap (18dp Squircle)
Bold Black Border (2.5dp)
Single Consistent Light Theme
Direct Physical Response
```

### 1.2 컬러 팔레트 (단일 라이트 테마)

| 토큰 명칭 | 색상 코드 | 용도 및 시각 역할 |
|---|---|---|
| App Background | `#F2EEE7` | 메인 화면 및 오버레이 배경, 차분하고 맑은 중립 아이보리 |
| Surface | `#FCFAF6` | 카드 표면, 모달/입력창 표면, 부드러운 크림 아이보리 |
| Surface Soft | `#E7E2D9` | 선택 상태, 탭 피드백, 짙어지는 보조 베이지 |
| Surface Muted | `#DBD4CB` | 눌림 상태(Pressed), 비활성 카드 배경 |
| Background Empty | `#EAE5DC` | `+ 추가` 빈 슬롯 배경, 오트밀 베이지 |
| Border | `#1E1B18` | 모든 카드와 버튼의 선명하고 묵직한 볼드 블랙 테두리 |
| Text Primary | `#1E1B18` | 카드 제목, 헤더, 주요 라벨 (또렷한 딥 블랙) |
| Text Secondary | `#5C554E` | 보조 라벨, 설명 텍스트 (차분한 웜 그레이) |
| Text Muted | `#8C8278` | 비활성 라벨 및 비활성 안내 문구 |
| Text Danger / Error | `#C2410C` | 오류 및 삭제 경고 |
| Accent | `#C7D7E8` | 포인트 강조, 연결 상태 뱃지, Glow (소프트 스카이 슬레이트) |
| Accent Pressed | `#A1BDD6` | 포인트 요소의 눌림 상태 |

### 1.3 형태 및 치수 (Shape & Metrics)

* **Border Width**: 모든 카드, 빈 슬롯, 오버레이 패널의 외곽선은 **`2.5.dp`** (`#1E1B18` 고정)를 적용한다.
* **Corner Radius**: 카드 및 주요 컨트롤의 모서리는 **`18.dp`** (알약/조약돌형 키캡 스쿼클)를 적용한다.
* **Pressed 피드백**: 탭 시 미세한 스케일 다운(`0.97f`)과 함께 배경색이 `#DBD4CB`(Surface Muted)로 전환되는 촉각 피드백을 제공한다.
* **타이포그래피**: 시스템 기본 폰트(`FontFamily.Default`)를 사용하되, 2.5dp 볼드 테두리와의 시각적 균형을 맞추기 위해 텍스트 가중치를 **`FontWeight.SemiBold`(600)** 중심으로 통일한다.

### 1.4 3단계 시각 위계 (Depth Hierarchy)

동일한 조약돌 키캡 규격(높이 92dp, 2.5dp 테두리, 18dp 곡률) 안에서 사용자가 카드 역할을 직관적으로 구분할 수 있도록 3단계 면(Surface) 위계를 적용한다:

1. **1단계 (루트 바탕)**: `BibataAppBackground #F2EEE7` - 최하위 홈/루트 화면 및 오버레이 기본 배경.
2. **2단계 (서브 폴더 서피스)**: `BibataSurfaceSoft #E7E2D9` - 홈의 **카테고리 카드** 및 카테고리 진입 시 펼쳐지는 **상세 화면/패널 배경**. 한글 텍스트 없이 단독 **폴더 아이콘(`CategoryFolderIcon`)**만 배치하여 군더더기 없이 정갈한 묶음(그룹) 메타포를 부여한다.
3. **3단계 (솟아오른 실행 키캡)**: `BibataSurface #FCFAF6` - 바로 누를 수 있는 **액션 카드**. 크림 아이보리 키캡 위에 신뢰감 있는 소프트 블루 `BibataTextAction #2C567E` 실행 라벨을 노출하여 즉각적인 액션 실행 메타포를 제공한다.

---

## 2. 카드형 항목 상태

| 상태 | 컨테이너 배경 | 테두리 | 텍스트 / 라벨 | 인터랙션 |
|---|---|---|---|---|
| 카테고리 카드 (Default) | `Surface Soft #E7E2D9` | `2.5dp #1E1B18` | 단독 📁 폴더 아이콘 (글자 라벨 없음) | 탭 시 카테고리 상세 진입 |
| 액션 카드 (Default) | `Surface #FCFAF6` | `2.5dp #1E1B18` | `Text Action #2C567E` (실행 유형 라벨) | 탭 시 저장된 액션 실행 |
| Pressed (누름 상태) | `Surface Muted #DBD4CB` | `2.5dp #1E1B18` | 상태 유지 | `0.97f` 스케일 다운 |
| Empty (빈 슬롯) | `Background Empty #EAE5DC` | `2.5dp #1E1B18` | `Text Secondary #5C554E` ("+ 추가") | 탭 시 생성 흐름 시작 |
| Disabled (비활성 카드) | `Surface #FCFAF6` (alpha 50%) | `2.5dp #1E1B18` | `Text Muted #8C8278` ("비활성 · 동작") | 탭 시 비활성 안내 토스트 |
| Connected (연결 기기) | `Surface #FCFAF6` | `2.5dp #1E1B18` + 8단 소프트 블룸 글로우 | `1.5dp` 테두리 + 🟢 라이브 그린 닷 콤팩트 뱃지 | 연결 상태 펄스 글로우 |

---

## 3. Android UX 및 오버레이 기준

### 3.1 오버레이 패널 스타일

1. 패널 배경은 `App Background #F2EEE7`을 약간 투명하게(`alpha = 0.96f`) 사용하여 뒤 화면의 맥락을 살리면서 독립된 플로팅 조약돌 패널 느낌을 전달한다.
2. 오버레이 패널 또한 카드를 감싸는 상위 컨테이너로서 **`18.dp` 둥근 모서리**와 **`2.5.dp #1E1B18` 볼드 테두리**를 유지한다.
3. 카드 그리드는 한눈에 훑고 바로 탭할 수 있도록 컴팩트하고 균일한 패딩을 유지한다.

### 3.2 화면 전환 및 플리커링 방지 원칙 (Ready Gate 정책)

앱 또는 오버레이가 열릴 때 화면이 번쩍거리거나 빈 화면/미완성 슬롯이 잠깐 보였다가 바뀌는 플리커링(Flickering)을 원천 차단하기 위해 **"데이터가 완벽히 준비된 후 화면을 연다(Ready Gate)"**는 원칙을 따른다.

1. **Window-Level Ready Gate (오버레이 윈도우 등록 지연)**:
   - `DeckOverlayService` 시작 즉시 빈 상태로 `windowManager.addView()`를 호출하지 않는다.
   - Room DB에서 카테고리와 루트 카드의 첫 번째 방출(`isReady == true`)이 완료된 시점에 윈도우를 화면에 추가하여, 첫 프레임부터 완성된 레이아웃만 노출한다. (최대 350ms 타임아웃 안전망 유지)
2. **시스템 액티비티 전환 플래시 차단**:
   - 오버레이를 띄우고 즉시 종료되는 런처 액티비티(`DeckEntryPointRouter`)는 `finishAndRemoveTask()`를 쓰지 않고 가벼운 `finish()`와 트랜지션 애니메이션 제거(`overrideActivityTransition(0, 0)`)를 사용한다.
   - `finishAndRemoveTask()`는 태스크 파괴로 인해 안드로이드 시스템이 홈 화면 런처를 리셋/재렌더링하는 번쩍임을 유발하므로 금지한다.
3. **UI 컴포넌트 내부 1프레임 상태 지연 방지**:
   - 그리드가 비어있는지(`isEmpty`) 판단할 때는 `reorderState` 같은 내부 비동기 상태 대신, 상위에서 전달받은 원본 데이터(`tiles`, `actionCards`)를 기준으로 직접 검사한다.
   - 드래그 재정렬 컴포넌트(`ReorderableGridState`)는 기본값 `emptyList()`가 아닌 전달받은 `items`(`initialItems`)로 즉시 초기화하여, 첫 컴포지션 프레임에 빈 슬롯이 번쩍 나타났다 사라지는 현상을 방지한다.

---

## 4. 정밀 벡터 아이콘 시스템 (Icon Design System)

DeckDeckDeck의 모든 아이콘은 **`ui-ux-pro-max` 디자인 인텔리전스 스킬**을 기반으로 자체 제작된 **정밀 기하학적 Canvas 벡터 그래픽**을 표준으로 채택한다. 범용 라이브러리(Material Icons)나 래스터 이미지(PNG)를 쓰지 않고, Bibata-Warm-Ivory 조약돌 키캡 특유의 묵직하고 둥근 촉각 메타포를 100% 일체화한다.

### 4.1 아이콘 제작 5대 핵심 원칙

1. **No External Raster / No Emoji (순수 벡터 코드 렌더링)**:
   - 비트맵 이미지나 이모지(⚙️, 📁 등)를 시스템/제어 아이콘으로 절대 사용하지 않는다.
   - 외부 의존성 없이 Jetpack Compose `Canvas`와 `Path`, `drawCircle`, `drawArc`로 직접 수학적 기하학을 작도한다. 해상도에 구애받지 않고 극도로 선명하며 가볍다.

2. **조약돌 키캡 일관성 (Stroke & Cap Discipline)**:
   - **선 두께(Stroke Width)**: 기본 **`1.5.dp ~ 1.8.dp`** 범위를 엄격히 유지한다. 너무 얇아 흐릿하거나 너무 두꺼워 뭉개지지 않도록 볼륨감을 통일한다.
   - **끝단 및 모서리 라운딩**: 모든 선과 패스에 **`StrokeCap.Round`**와 **`StrokeJoin.Round`**를 필수로 적용한다. 날카로운 각진 모서리를 배제하고 조약돌 키캡의 부드러운 촉각 감성을 전달한다.

3. **Theme & Context 자동 동기화 (LocalContentColor 연동)**:
   - 모든 아이콘 함수의 기본 색상 파라미터는 **`tint: Color = LocalContentColor.current`**를 필수로 채택한다.
   - 버튼, 칩(`DeckChip`), 카드 표면의 텍스트 색상(`BibataTextPrimary`, `BibataTextSecondary`)과 100% 자동 연동되어, 배경색이 바뀌어도 아이콘이 묻히거나 보이지 않는 현상을 원천 방지한다.

4. **기하학적 대칭 및 동심원 설계 (Geometric Golden Ratio)**:
   - 뷰포트 크기(`w = size.width`, `h = size.height`)에 대한 상대 비율(`0.0f ~ 1.0f`)로 좌표를 계산하여 크기 변경(`16dp`, `18dp`, `24dp`) 시에도 황금비율을 유지한다.
   - 호(Arc)나 원은 중심점(Center)과 반지름(Radius)을 정확히 일치시켜 편심 왜곡을 방지한다.
     - *예시 (Wi-Fi)*: 하단 원형 닷을 원점으로 `startAngle = 225f, sweepAngle = 90f` 적용 → 270도(수직) 기준 좌우 45도 완벽 대칭.
     - *예시 (블루투스)*: Bluetooth SIG 공식 규격 1-Path 대칭 패스 적용 → 45도 교차각과 날개 완벽 정렬.

5. **안정적인 인터랙션 피드백 (Tactile Press Feedback)**:
   - 아이콘이 단독 클릭 가능한 버튼(`IconButton`)에 들어갈 때는 모바일 터치 타깃 최소 `44~48dp`를 확보하고, 누름 시 `0.96f~0.97f` 스케일 애니메이션(`animateFloatAsState`)과 함께 반응하도록 구성한다.

---

### 4.2 새 아이콘 제작 템플릿

새로운 아이콘을 추가할 때는 아래 템플릿 패턴을 그대로 복사하여 기하학 패스만 정의한다:

```kotlin
@Composable
internal fun CustomVectorIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.6.dp.toPx()

        // 1. 대칭 좌표 계산 (0.0f ~ 1.0f 비율)
        val cx = w * 0.50f
        val cy = h * 0.50f

        // 2. StrokeCap.Round / StrokeJoin.Round 필수 적용
        drawLine(
            color = tint,
            start = Offset(w * 0.20f, cy),
            end = Offset(w * 0.80f, cy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}
```

---

### 4.3 전체 아이콘 카탈로그 (총 11종)

| 분류 | 컴포넌트명 | 위치 파일 | 주요 기하학 규격 | 용도 |
|---|---|---|---|---|
| **시스템** | `SettingsGearIcon` | `DeckSystemIcons.kt` | 8개 방사형 라운드 돌기 + 중앙 림 원 + 중앙 홀 | 헤더/설정 버튼 |
| **시스템** | `CloseIcon` | `DeckSystemIcons.kt` | 45도 대칭 교차선, 1.8dp 볼드 라운드 X | 오버레이 닫기 |
| **시스템** | `BackArrowIcon` | `DeckSystemIcons.kt` | 수평 화살대 + 45도 대칭 날개, 라운드 조인 | 뒤로가기 탐색 |
| **시스템** | `AddIcon` | `DeckSystemIcons.kt` | 중심 대칭 십자선 (+), 1.8dp 라운드 캡 | 항목/카드 추가 |
| **시스템** | `MoreVertIcon` | `DeckSystemIcons.kt` | 수직 정렬 3개 솔리드 닷 (Radius 1.6dp) | 카드 더보기 메뉴 |
| **시스템** | `EditPencilIcon` | `DeckSystemIcons.kt` | 45도 기울어진 펜촉 + 바디 + 캡 라인 | 수정 메뉴 아이템 |
| **시스템** | `CategoryFolderIcon` | `DeckSystemIcons.kt` | 베지어 곡률 탭 + 둥근 모서리 본체 | 카테고리 폴더 메타포 |
| **액션** | `CopyTextIcon` | `DeckActionIcons.kt` | 뒷장 겹친 문서 + 앞장 둥근 사각 + 내부 텍스트 2선 | 텍스트 복사 카드 |
| **액션** | `WebIcon` | `DeckActionIcons.kt` | 정밀 구체 + 적도선 + 자오선 타원 + 상/하단 위도 호 | 웹 링크 열기 카드 |
| **액션** | `BluetoothIcon` | `DeckActionIcons.kt` | Bluetooth SIG 표준 1-Path 대칭 벡터 (45도 날개) | 블루투스 기기 카드 |
| **액션** | `WirelessDebuggingIcon` | `DeckActionIcons.kt` | 중심 닷 + 90도 스위프 2중 동심원 Wi-Fi 호 | 무선 디버깅 실행 카드 |


