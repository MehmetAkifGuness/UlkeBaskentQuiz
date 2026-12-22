# API ve veri tipi sözleşmesi

Bu belge endpoint ve JSON tiplerinin okunabilir dizinidir. Ayrıntılı validation/default/enum bildirimi reference/contracts.json ekindedir. Bu ek bir servis uygulaması değildir; tasarım sözleşmesidir. Tanımlanmayan alan veya HTTP davranışı için tahmin ederek kod yazma, eksikliği ERRATA.md'ye kaydet.

## Ortak davranış

REST yolları /api altında sunulur. Korumalı işlemler Bearer JWT kullanır. Kayıt ve giriş 200 döner. Aktif tek kişilik oyun yoksa resume, başarılı çıkış, hesap silme, özel avatar silme ve düello/fetih odasından ayrılma 204 döner. Kaldırılan misafir girişi 404 döner. Avatar yükleme multipart, görüntü indirme ikili içerik kullanır. Yapılandırılmış hata yanıtlarında timestamp, status, error, code, message, path ve varsa details alanları bulunur.

## Endpoint bildirimleri

Aşağıdaki imzalar route, query/path/header/body ve yanıt tipini tanımlar. Java annotation gösterimi protokolü belirtir; servis implementasyonu sağlanmaz.

### AuthController

    @RequestMapping("/api/auth")

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request);

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request);

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleLogin(@Valid @RequestBody GoogleLoginRequest request);

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorization);

    @PostMapping("/guest")
    public ResponseEntity<Void> guestLoginRemoved();

    @PostMapping("/verify")
    public ResponseEntity<AuthResponse> verify(@Valid @RequestBody VerifyCodeRequest request);

    @PostMapping("/forgot-password")
    public ResponseEntity<AuthResponse> forgotPassword(@Valid @RequestBody ResetPasswordRequest request);

    @PostMapping("/reset-password")
    public ResponseEntity<AuthResponse> resetPassword(@Valid @RequestBody NewPasswordRequest request);

    @PostMapping("/resend-verification")
    public ResponseEntity<AuthResponse> resendVerification(@RequestParam String email);


### ConquestRestController

    @RequestMapping("/api/conquest")

    @PostMapping("/sessions")
    public ResponseEntity<CreateConquestSessionResponse> createSession(
    @RequestBody CreateConquestSessionRequest request,
    Authentication authentication
    );

    @PostMapping("/sessions/{roomCode}/join")
    public ResponseEntity<JoinConquestSessionResponse> joinSession(
    @PathVariable String roomCode,
    @RequestBody JoinConquestSessionRequest request,
    Authentication authentication
    );

    @PostMapping("/quick-match")
    public ResponseEntity<CreateConquestSessionResponse> quickMatch(
    @RequestBody CreateConquestSessionRequest request,
    Authentication authentication
    );

    @PostMapping("/sessions/{sessionId}/leave")
    public ResponseEntity<Void> leaveSession(
    @PathVariable String sessionId,
    @RequestBody StartConquestGameRequest request, Authentication authentication
    );

    @PostMapping("/sessions/{sessionId}/pause")
    public ResponseEntity<ConquestSessionStateDto> pauseSession(
    @PathVariable String sessionId,
    @RequestBody StartConquestGameRequest request,
    Authentication authentication
    );

    @PostMapping("/sessions/{sessionId}/resume")
    public ResponseEntity<ConquestSessionStateDto> resumeSession(
    @PathVariable String sessionId,
    @RequestBody StartConquestGameRequest request,
    Authentication authentication
    );

    @GetMapping("/sessions/{sessionId}/access")
    public com.gunes.DunyaUlkeleri.security.RoomAccessService.Access getAccess(
    @PathVariable String sessionId, Authentication authentication);

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ConquestSessionStateDto> getSessionState(
    @PathVariable String sessionId, Authentication authentication);


### ConquestWebSocketController

    @MessageMapping("/conquest.start")
    public void startGame(StartConquestGameRequest request);

    @MessageMapping("/conquest.answer")
    public void submitAnswer(SubmitConquestAnswerRequest request);

    @MessageMapping("/conquest.state")
    public void publishStateRequest(StartConquestGameRequest request);

    @MessageMapping("/conquest.ready")
    public void setReady(SetConquestReadyRequest request);

    @MessageMapping("/conquest.leave")
    public void leave(StartConquestGameRequest request);


### DuelRestController

    @RequestMapping("/api/duel")

    @PostMapping("/sessions")
    public ResponseEntity<CreateDuelSessionResponse> createSession(
    @RequestBody CreateDuelSessionRequest request,
    Authentication authentication
    );

    @PostMapping("/sessions/{roomCode}/join")
    public ResponseEntity<JoinDuelSessionResponse> joinSession(
    @PathVariable String roomCode,
    @RequestBody JoinDuelSessionRequest request,
    Authentication authentication
    );

    @PostMapping("/quick-match")
    public ResponseEntity<CreateDuelSessionResponse> quickMatch(
    @RequestBody CreateDuelSessionRequest request,
    Authentication authentication
    );

    @PostMapping("/sessions/{sessionId}/leave")
    public ResponseEntity<Void> leaveSession(
    @PathVariable String sessionId,
    @RequestBody LeaveDuelSessionRequest request, Authentication authentication
    );

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<DuelSessionStateDto> getSessionState(
    @PathVariable String sessionId, Authentication authentication);

    @GetMapping("/sessions/{sessionId}/access")
    public com.gunes.DunyaUlkeleri.security.RoomAccessService.Access getAccess(
    @PathVariable String sessionId, Authentication authentication);


### DuelWebSocketController

    @MessageMapping("/duel.answer")
    public void submitAnswer(SubmitDuelAnswerRequest request);

    @MessageMapping("/duel.state")
    public void publishStateRequest(LeaveDuelSessionRequest request);

    @MessageMapping("/duel.leave")
    public void leave(LeaveDuelSessionRequest request);


### GameController

    @RequestMapping("/api/game")

    @PostMapping("/start")
    public ResponseEntity<GameStatusResponse> startGame(
    @RequestParam String category,
    @RequestParam String mode,
    Authentication authentication);

    @PostMapping("/submit")
    public ResponseEntity<GameStatusResponse> submitAnswer(
    @Valid @RequestBody GameAnswerRequest request,
    Authentication authentication);

    @GetMapping("/dictionary")
    public ResponseEntity<List<DictionaryResponse>> getDictionary();

    @GetMapping("/resume")
    public ResponseEntity<GameStatusResponse> resumeGame(Authentication authentication);


### MultiplayerHistoryController

    @GetMapping("/api/user/multiplayer-history")
    public List<MultiplayerHistoryService.MatchSummary> list(Authentication authentication);


### UserController

    @RequestMapping("/api/user")

    @GetMapping("/session")
    public ResponseEntity<Void> checkSession();

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getUserProfile();

    @PutMapping("/leaderboard-name-visibility")
    public ResponseEntity<UserProfileResponse> updateLeaderboardNameVisibility(
    @RequestBody Boolean visible, Authentication authentication);

    @PutMapping("/leaderboard-avatar-visibility")
    public ResponseEntity<UserProfileResponse> updateLeaderboardAvatarVisibility(
    @RequestBody Boolean visible, Authentication authentication);

    @GetMapping("/my-category-scores")
    public ResponseEntity<Map<String, Integer>> getMyCategoryScores(Authentication authentication);

    @GetMapping("/recent-sessions")
    public ResponseEntity<List<RecentSessionResponse>> getRecentSessions(
    Authentication authentication,
    @RequestParam(defaultValue = "3") int limit);

    @GetMapping("/leaderboard/{category}")
    public ResponseEntity<List<LeaderboardEntryResponse>> getCategoryLeaderboard(
    @PathVariable String category,
    @RequestParam(defaultValue = "MIXED") String mode,
    Authentication authentication);

    @GetMapping("/league-leaderboard")
    public ResponseEntity<LeagueLeaderboardResponse> getLeagueLeaderboard(Authentication authentication);

    @GetMapping("/mistakes")
    public ResponseEntity<Set<Question>> getUserMistakes(Authentication authentication);

    @DeleteMapping("/mistakes/{questionId}")
    public ResponseEntity<String> removeMistake(@PathVariable Long questionId, Authentication authentication);

    @PutMapping("/avatar/{avatarId}")
    public ResponseEntity<String> updateAvatar(@PathVariable Integer avatarId);

    @PutMapping("/username")
    public ResponseEntity<AuthResponse> updateUsername(@RequestBody UpdateUsernameRequest request);

    @PostMapping(value = "/avatar/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserProfileResponse> uploadCustomAvatar(@RequestParam("avatar") MultipartFile avatar);

    @DeleteMapping("/avatar/custom")
    public ResponseEntity<Void> clearCustomAvatar();

    @GetMapping("/avatar/image/{username}")
    public ResponseEntity<byte[]> getCustomAvatarImage(@PathVariable String username, Authentication authentication);

    @DeleteMapping("/account")
    public ResponseEntity<Void> deleteAccount(Authentication authentication);


## JSON veri tipleri

Alan sırası JSON için zorunlu değildir. Java türleri JSON karşılıklarına dönüştürülür; Long/int sayı, String metin, boolean mantıksal, List dizi, Map nesnedir. Nullable/validation kuralları tip eki ve modül promptundadır.

### CreateConquestSessionRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| username | String | Bildirilmemiş |
| colorHex | String | Bildirilmemiş |
| continentFilter | String | Bildirilmemiş |

### CreateDuelSessionRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| username | String | Bildirilmemiş |
| category | String | Bildirilmemiş |
| mode | String | Bildirilmemiş |
| vsBot | Boolean | Bildirilmemiş |
| botDifficulty | String | Bildirilmemiş |

### GameAnswerRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | Long | Bildirilmemiş |
| capitalGuess | String | Bildirilmemiş |
| countryName | String | Bildirilmemiş |
| capitalName | String | Bildirilmemiş |
| timeTaken | double | Bildirilmemiş |

### GoogleLoginRequest

Record bileşenleri ve annotation kuralları:

    @NotBlank String idToken

### JoinConquestSessionRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| username | String | Bildirilmemiş |
| colorHex | String | Bildirilmemiş |

### JoinDuelSessionRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| username | String | Bildirilmemiş |

### LeaveDuelSessionRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| playerId | String | Bildirilmemiş |

### LoginRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| username | String | Bildirilmemiş |
| password | String | Bildirilmemiş |

### NewPasswordRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| email | String | Bildirilmemiş |
| resetCode | String | Bildirilmemiş |
| newPassword | String | Bildirilmemiş |

### RegisterRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| username | String | Bildirilmemiş |
| email | String | Bildirilmemiş |
| password | String | Bildirilmemiş |

### ResetPasswordRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| email | String | Bildirilmemiş |

### SetConquestReadyRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| playerId | String | Bildirilmemiş |
| ready | boolean | Bildirilmemiş |

### StartConquestGameRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| playerId | String | Bildirilmemiş |

### SubmitConquestAnswerRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| playerId | String | Bildirilmemiş |
| selectedIsoCode | String | Bildirilmemiş |
| selectedCountryName | String | Bildirilmemiş |

### SubmitDuelAnswerRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| playerId | String | Bildirilmemiş |
| selectedOption | String | Bildirilmemiş |

### UpdateUsernameRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| username | String | Bildirilmemiş |

### VerifyCodeRequest

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| email | String | Bildirilmemiş |
| code | String | Bildirilmemiş |

### AuthResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| token | String | Bildirilmemiş |
| username | String | Bildirilmemiş |
| message | String | Bildirilmemiş |

### ConquestErrorDto

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| code | String | Bildirilmemiş |
| message | String | Bildirilmemiş |

### ConquestPlayerDto

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| playerId | String | Bildirilmemiş |
| username | String | Bildirilmemiş |
| colorHex | String | Bildirilmemiş |
| type | String | Bildirilmemiş |
| score | int | Bildirilmemiş |
| conqueredCount | int | Bildirilmemiş |
| remainingLives | int | Bildirilmemiş |
| connected | boolean | Bildirilmemiş |
| ready | boolean | Bildirilmemiş |

### ConquestRoundDto

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| roundNumber | int | Bildirilmemiş |
| targetIsoCode | String | Bildirilmemiş |
| targetCountryName | String | Bildirilmemiş |
| locked | boolean | Bildirilmemiş |
| winnerPlayerId | String | Bildirilmemiş |
| startedAt | Instant | Bildirilmemiş |
| finishedAt | Instant | Bildirilmemiş |

### ConquestSessionStateDto

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| roomCode | String | Bildirilmemiş |
| status | String | Bildirilmemiş |
| selectedContinentFilter | String | Bildirilmemiş |
| hostPlayerId | String | Bildirilmemiş |
| quickMatch | boolean | Bildirilmemiş |
| pauseUsed | boolean | Bildirilmemiş |
| players | List<ConquestPlayerDto> | Bildirilmemiş |
| conqueredCountryColors | Map<String, String> | Bildirilmemiş |
| currentRound | ConquestRoundDto | Bildirilmemiş |
| playableIsoCodes | List<String> | Bildirilmemiş |
| lastEventMessage | String | Bildirilmemiş |
| lastWinnerPlayerId | String | Bildirilmemiş |
| roundLocked | boolean | Bildirilmemiş |

### CreateConquestSessionResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| roomCode | String | Bildirilmemiş |
| playerId | String | Bildirilmemiş |

### CreateDuelSessionResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| roomCode | String | Bildirilmemiş |
| playerId | String | Bildirilmemiş |

### DictionaryResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| countryName | String | Bildirilmemiş |
| capitalName | String | Bildirilmemiş |
| continent | String | Bildirilmemiş |

### DuelErrorDto

Record bileşenleri ve annotation kuralları:

    String code, String message

### DuelPlayerDto

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| playerId | String | Bildirilmemiş |
| username | String | Bildirilmemiş |
| score | int | Bildirilmemiş |
| connected | boolean | Bildirilmemiş |

### DuelRoundDto

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| roundNumber | int | Bildirilmemiş |
| questionText | String | Bildirilmemiş |
| options | List<String> | Bildirilmemiş |
| locked | boolean | Bildirilmemiş |
| winnerPlayerId | String | Bildirilmemiş |
| startedAt | Instant | Bildirilmemiş |
| deadlineAt | Instant | Bildirilmemiş |
| correctAnswer | String | Bildirilmemiş |

### DuelSessionStateDto

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| roomCode | String | Bildirilmemiş |
| status | String | Bildirilmemiş |
| category | String | Bildirilmemiş |
| mode | String | Bildirilmemiş |
| quickMatch | boolean | Bildirilmemiş |
| lastEventMessage | String | Bildirilmemiş |
| lastAnsweredPlayerId | String | Bildirilmemiş |
| lastAnswerCorrect | Boolean | Bildirilmemiş |
| lastAnsweredRoundNumber | Integer | Bildirilmemiş |
| winnerUsername | String | Bildirilmemiş |
| finished | boolean | Bildirilmemiş |
| players | List<DuelPlayerDto> | Bildirilmemiş |
| currentRound | DuelRoundDto | Bildirilmemiş |

### GameStatusResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | Long | Bildirilmemiş |
| lastAnswerCorrect | Boolean | Bildirilmemiş |
| lastCorrectAnswer | String | Bildirilmemiş |
| currentScore | int | Bildirilmemiş |
| remainingLives | int | Bildirilmemiş |
| countryName | String | Bildirilmemiş |
| options | List<String> | Bildirilmemiş |
| message | String | Bildirilmemiş |
| finished | boolean | Bildirilmemiş |
| questionText | String | Bildirilmemiş |
| ghostName | String | Bildirilmemiş |
| ghostScore | Integer | Bildirilmemiş |
| totalQuestions | Integer | Bildirilmemiş |
| remainingQuestions | Integer | Bildirilmemiş |

### JoinConquestSessionResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| roomCode | String | Bildirilmemiş |
| playerId | String | Bildirilmemiş |

### JoinDuelSessionResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| sessionId | String | Bildirilmemiş |
| roomCode | String | Bildirilmemiş |
| playerId | String | Bildirilmemiş |

### LeaderboardEntryResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| username | String | Bildirilmemiş |
| score | Integer | Bildirilmemiş |
| avatarId | Integer | Bildirilmemiş |
| hasCustomAvatar | boolean | Bildirilmemiş |
| currentUser | boolean | Bildirilmemiş |

### LeagueLeaderboardEntryResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| rank | int | Bildirilmemiş |
| username | String | Bildirilmemiş |
| trophies | int | Bildirilmemiş |
| league | String | Bildirilmemiş |
| avatarId | Integer | Bildirilmemiş |
| hasCustomAvatar | boolean | Bildirilmemiş |
| currentUser | boolean | Bildirilmemiş |

### LeagueLeaderboardResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| season | int | Bildirilmemiş |
| totalPlayers | long | Bildirilmemiş |
| topPlayers | List<LeagueLeaderboardEntryResponse> | Bildirilmemiş |
| currentUser | LeagueLeaderboardEntryResponse | Bildirilmemiş |

### RecentSessionResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| id | Long | Bildirilmemiş |
| category | String | Bildirilmemiş |
| gameMode | String | Bildirilmemiş |
| currentScore | int | Bildirilmemiş |
| remainingLives | int | Bildirilmemiş |
| finished | boolean | Bildirilmemiş |
| createdAt | LocalDateTime | Bildirilmemiş |
| updateAt | LocalDateTime | Bildirilmemiş |

### UserAvatarImageResponse

Record bileşenleri ve annotation kuralları:

    String contentType, byte[] bytes

### UserProfileResponse

| Alan | Tür | Bildirilen varsayılan |
| --- | --- | --- |
| username | String | Bildirilmemiş |
| email | String | Bildirilmemiş |
| creationDate | LocalDateTime | Bildirilmemiş |
| maxWinStreak | int | Bildirilmemiş |
| totalGamesPlayed | int | Bildirilmemiş |
| totalMasteryPoints | long | Bildirilmemiş |
| trophies | int | Bildirilmemiş |
| league | String | Bildirilmemiş |
| leagueMinTrophies | int | Bildirilmemiş |
| nextLeague | String | Bildirilmemiş |
| nextLeagueMinTrophies | int | Bildirilmemiş |
| trophiesToNextLeague | int | Bildirilmemiş |
| trophySeason | int | Bildirilmemiş |
| seasonDaysRemaining | int | Bildirilmemiş |
| avatarId | Integer | Bildirilmemiş |
| hasCustomAvatar | boolean | Bildirilmemiş |
| showUsernameOnLeaderboard | boolean | Bildirilmemiş |
| showAvatarOnLeaderboard | boolean | Bildirilmemiş |
| hasPlayedDaily | boolean | Bildirilmemiş |
| dailyStreak | Integer | Bildirilmemiş |

## Alan anlamları ve hata konuları

- GameStatusResponse.countryName, bayrak modunda katalogdaki tam Türkçe ülke adıdır; ISO koduna dönüştürülmez. Başkentten ülkeye soruda null olabilir; soru questionText ile gösterilir. Bu lookup verisinin istemciye verilmesi tam anti-cheat gizliliği garantisi sayılmaz.
- Düelloda COUNTRY_TO_CAPITAL / CAPITAL_TO_COUNTRY / MIXED kullanılır; tek kişilik bayrak modu düelloya taşınmaz.
- /topic/duel/{sessionId}/errors: DuelErrorDto(code,message).
- /topic/conquest/{sessionId}/errors: ConquestErrorDto(code,message).
- Hata abonelikleri aynı oda üyeliği ve geçerli oturum kontrolüne tabidir; /user için yeni bir hata kuyruğu icat edilmez.
