package com.example.i18n

object AppStrings {

    fun isBn(lang: String): Boolean = lang == "bn"

    fun t(lang: String, en: String): String {
        if (!isBn(lang)) return en
        return BN_MAP[en] ?: en
    }

    fun matchesCount(lang: String, count: Int): String =
        if (isBn(lang)) "$count টি ম্যাচ পাওয়া গেছে" else "$count matches found"

    fun slotsJoined(lang: String, joined: Int, total: Int): String =
        if (isBn(lang)) "$joined/$total জয়েন" else "$joined/$total Joined"

    fun slotsLeft(lang: String, left: Int): String =
        if (isBn(lang)) "$left বাকি" else "$left Left"

    fun playerIdLabel(lang: String, id: String): String =
        if (isBn(lang)) "প্লেয়ার আইডি: $id" else "Player ID: $id"

    fun translateTrxTitle(lang: String, rawTitle: String): String {
        if (!isBn(lang)) return rawTitle
        if (rawTitle.startsWith("Add Money (") && rawTitle.endsWith(")")) {
            val method = rawTitle.removePrefix("Add Money (").removeSuffix(")")
            return "টাকা যোগ ($method)"
        }
        if (rawTitle.startsWith("Withdraw (") && rawTitle.endsWith(")")) {
            val method = rawTitle.removePrefix("Withdraw (").removeSuffix(")")
            return "উইথড্র ($method)"
        }
        if (rawTitle.startsWith("Joined ")) {
            val matchTitle = rawTitle.removePrefix("Joined ")
            return "জয়েন: $matchTitle"
        }
        return rawTitle
    }

    private val BN_MAP = mapOf(
        "Home" to "হোম",
        "Matches" to "ম্যাচ",
        "Wallet" to "ওয়ালেট",
        "Login" to "লগইন",
        "Guest User" to "অতিথি ইউজার",
        "Login to participate" to "অংশ নিতে লগইন করুন",
        "Login / Sign Up" to "লগইন / সাইন আপ",
        "Edit" to "এডিট",
        "Game Name" to "গেমের নাম",
        "Not Set" to "সেট করা নেই",
        "UID" to "UID",
        "Phone" to "ফোন",
        "Total Balance" to "মোট ব্যালেন্স",
        "Go to Wallet" to "ওয়ালেটে যান",
        "Won" to "জেতা",
        "Earned" to "আয়",
        "Shortcuts" to "শর্টকাট",
        "My Matches" to "আমার ম্যাচ",
        "Match History" to "ম্যাচের ইতিহাস",
        "Leaderboard" to "লিডারবোর্ড",
        "Support & Settings" to "সাপোর্ট ও সেটিংস",
        "Security & Payment" to "নিরাপত্তা ও পেমেন্ট",
        "Help Center" to "সাহায্য কেন্দ্র",
        "Join Community" to "কমিউনিটিতে যোগ দিন",
        "Match Rules" to "ম্যাচের নিয়ম",
        "Account" to "অ্যাকাউন্ট",
        "Logout" to "লগআউট",
        "FREE FIRE" to "FREE FIRE",
        "Other Matches" to "অন্যান্য ম্যাচ",
        "No categories yet" to "এখনো কোনো ক্যাটাগরি নেই",
        "No matches found" to "কোনো ম্যাচ পাওয়া যায়নি",
        "Win" to "পুরস্কার",
        "Fee" to "ফি",
        "Slots" to "স্লট",
        "LIVE" to "লাইভ",
        "LIVE / ENDED" to "লাইভ / শেষ",
        "Coming Soon" to "শিগগিরই আসছে",
        "JOIN NOW" to "এখনই জয়েন করুন",
        "JOINED" to "জয়েন",
        "FULL" to "পূর্ণ",
        "Track your games" to "আপনার গেম দেখুন",
        "Upcoming" to "আসন্ন",
        "History" to "ইতিহাস",
        "FINISHED" to "শেষ",
        "WINNER" to "বিজয়ী",
        "Room Credentials" to "রুমের তথ্য",
        "Room ID" to "রুম আইডি",
        "Password" to "পাসওয়ার্ড",
        "COPY" to "কপি",
        "ID & Pass will appear here 10 mins before match." to "ম্যাচের ১০ মিনিট আগে আইডি ও পাসওয়ার্ড এখানে আসবে।",
        "Add Money" to "টাকা যোগ করুন",
        "Withdraw" to "উইথড্র",
        "Support" to "সাপোর্ট",
        "Transactions" to "লেনদেন",
        "No transactions" to "কোনো লেনদেন নেই",
        "pending" to "অপেক্ষমাণ",
        "success" to "সফল",
        "rejected" to "বাতিল",
        "Announcement" to "ঘোষণা",
        "Okay, Got it" to "ঠিক আছে, বুঝেছি",
        "Support & Contact" to "সাপোর্ট ও যোগাযোগ",
        "No contact links yet." to "এখনো কোনো যোগাযোগ লিংক নেই।",
        "Notifications" to "নোটিফিকেশন",
        "No notifications found" to "কোনো নোটিফিকেশন নেই",
        "Login to play matches & win" to "ম্যাচ খেলতে ও জিততে লগইন করুন",
        "Email Address" to "ইমেইল ঠিকানা",
        "Password" to "পাসওয়ার্ড",
        "Forgot password?" to "পাসওয়ার্ড ভুলে গেছেন?",
        "Login Now" to "লগইন করুন",
        "Don't have an account?" to "অ্যাকাউন্ট নেই?",
        "Sign Up" to "সাইন আপ",
        "Full Name" to "পুরো নাম",
        "Email" to "ইমেইল",
        "Create Account" to "অ্যাকাউন্ট তৈরি করুন",
        "Already have an account?" to "আগে থেকেই অ্যাকাউন্ট আছে?",
        "Confirm Join" to "জয়েন নিশ্চিত করুন",
        "Type" to "ধরন",
        "Map" to "ম্যাপ",
        "Prize" to "পুরস্কার",
        "Game Username" to "গেম ইউজারনেম",
        "Exact In-Game Name" to "হুবহু গেমের নাম",
        "Game UID (Optional)" to "গেম UID (ঐচ্ছিক)",
        "e.g. 123456789" to "যেমন 123456789",
        "I agree to the match rules & fair play policy." to "আমি ম্যাচের নিয়ম ও ফেয়ার প্লে নীতিতে একমত।",
        "Entry Fee" to "এন্ট্রি ফি",
        "Pay & Join" to "পে করে জয়েন করুন",
        "Insufficient Balance" to "ব্যালেন্স যথেষ্ট নয়",
        "Choose a method, then send money to the number below." to "একটা মাধ্যম বেছে নিচের নাম্বারে টাকা পাঠান।",
        "Send Money (Personal) Only." to "শুধু সেন্ড মানি (পার্সোনাল) করবেন।",
        "Personal Number" to "পার্সোনাল নাম্বার",
        "Amount Sent (e.g. 100)" to "পাঠানো টাকা (যেমন 100)",
        "TrxID (Required)" to "TrxID (আবশ্যক)",
        "Verify Payment" to "পেমেন্ট যাচাই করুন",
        "Available Balance" to "বর্তমান ব্যালেন্স",
        "Amount (min 100)" to "পরিমাণ (সর্বনিম্ন 100)",
        "Your bKash/Nagad Number" to "আপনার বিকাশ/নগদ নাম্বার",
        "Select Method" to "মাধ্যম বাছুন",
        "Submit Request" to "রিকোয়েস্ট পাঠান",
        "Edit Profile" to "প্রোফাইল এডিট",
        "App Username" to "অ্যাপ ইউজারনেম",
        "Display Name" to "দেখানোর নাম",
        "Changes left:" to "বাকি পরিবর্তন:",
        "Game Information" to "গেমের তথ্য",
        "In-Game Name" to "গেমের ভেতরের নাম",
        "Exact FF Name" to "হুবহু FF নাম",
        "Game UID" to "গেম UID",
        "FF UID" to "FF UID",
        "Save Changes" to "সেভ করুন",
        "Withdraw Info" to "উইথড্রর তথ্য",
        "bKash/Nagad Number" to "বিকাশ/নগদ নাম্বার",
        "Account Holder Name" to "অ্যাকাউন্টধারীর নাম",
        "Update Payment Info" to "পেমেন্ট তথ্য আপডেট করুন",
        "Fair Play Rules" to "ফেয়ার প্লে নিয়ম",
        "I Understand" to "বুঝেছি",
        "Copied!" to "কপি হয়েছে!",
        "Top Players" to "শীর্ষ প্লেয়ার",
        "No data available" to "কোনো তথ্য নেই",
        "Kills" to "কিল",
        "Score" to "স্কোর",
        "Refresh" to "রিফ্রেশ"
    )
}
