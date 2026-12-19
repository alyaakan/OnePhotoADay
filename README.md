# One Photo a Day (CTIS 487 group project)

Android app in Kotlin. Take one photo per day, add a mood and a note, see your days on a calendar, keep streaks, little diary of your life.

# What do the comments mean??
  ### AI, ekstra -> ai'dan alıp ekstra logic olarak uygulamaya göre eklenen bazı yerler. özellikle util folderında ve aktivetelerde var, onlara bakıp ona göre çalışalım.
  ### her file'ın başında o kodun nereden geldiği yazıyor oralara da bakarak neyin ne yaptığını, nereden geldiğini anlayabiliriz, onlara da bakılsın.

# Requirementlar nerede karşılanıyor!
  ### MainActivity - View Binding, RecyclerView (calendar), Room + LiveData, Material, Lottie (external library), starts the Worker
  ### AddEntryActivity - View Binding, Room (insert), Material (chips, text field, buttons, Snackbar), Sound (shutter on save)
  ### DetailActivity-	Gesture (swipe + double tap), View Binding, Room (update/delete), Material dialog
  ### CommunityActivity-	Retrofit JSON, Room, RecyclerView (grid), Material toolbar
  ### adapter/DayRecyclerViewAdapter-	RecyclerView with two layouts (item_day_photo / item_day_empty), View Binding
  ### adapter/PostRecyclerViewAdapter-	RecyclerView (grid items), View Binding
  ### db/PhotoDB, EntryDAO, PostDAO -	Room
  ### model/Entry, Post -	Room tables (+ JSON model for Post)
  ### model/Parent	- Retrofit JSON model
  ### model/CalendarDay	- Helper for the calendar (no specific requirement)
  ### retrofit/ApiClient, PhotoService, Constants, DataDownloader	- Retrofit JSON (jsonkeeper)
  ### worker/ReminderWorker, ReminderScheduler	- Worker
  ### util/SoundPlayer	- Sound file
  ### util/NotificationHelper	- Supports the Worker (reminder notification)
  ### util/DateUtil, StreakHelper, Moods, ImageStorage	- App logic (no specific requirement)
  ### adapter/ db/ model/ retrofit/ worker/ util/ folders	- Extra sub-package
  ### Lottie (flame animation) kullanımı - external library requirement 
