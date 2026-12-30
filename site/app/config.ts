export type Link = { text: string; href: string };

export type Part = string | Link;

export type SiteConfig = {
  name: string;
  repo: string;
  title: string;
  description: string;
  headline: { before: string; mark: string; after: string };
  lead: string;
  minAndroid: string;
  themeColor: { light: string; dark: string };
  preview: "light" | "dark";
  screen: { src: string; alt: string; width: number; height: number } | null;
  demo: { title: string; caption: string; video: string; poster: string; width: number; height: number } | null;
  features: { title: string; items: { name: string; text: string; icon: string }[]; aside: Part[] | null };
  privacy: {
    title: string;
    intro: string;
    services: { name: string; href: string; use: string; sent: string }[];
    outro: Part[];
  } | null;
  install: string[];
  closing: string;
  footer: { license: Part[]; links: Link[]; credits: Part[][] };
};

export const site: SiteConfig = {
  name: "Podkast",
  repo: "kacigaya/podkast",
  title: "Podkast: podcasts for Android",
  description: "An open-source podcast app for Android. Find shows, download episodes, and listen offline. No account, no ads.",
  headline: { before: "Podcasts for Android, ", mark: "without", after: " an account." },
  lead: "Find shows through Apple Podcasts or their RSS feed, and play them online or offline. Open source, no ads, no analytics.",
  minAndroid: "Android 8.0 or later",
  themeColor: { light: "#fff8f2", dark: "#17130b" },
  preview: "light",
  screen: null,
  demo: null,
  features: {
    title: "What it does",
    items: [
      {
        name: "Search and charts",
        text: "Search Apple Podcasts and browse its charts by topic and country, or add a show with its RSS feed.",
        icon: "M380-320q-109 0-184.5-75.5T120-580q0-109 75.5-184.5T380-840q109 0 184.5 75.5T640-580q0 44-14 83t-38 69l224 224q11 11 11 28t-11 28q-11 11-28 11t-28-11L532-372q-30 24-69 38t-83 14Zm0-80q75 0 127.5-52.5T560-580q0-75-52.5-127.5T380-760q-75 0-127.5 52.5T200-580q0 75 52.5 127.5T380-400Z",
      },
      {
        name: "Offline episodes",
        text: "Download episodes by hand or automatically for each podcast. Podkast can delete them after some time, or once you played them.",
        icon: "M480-337q-8 0-15-2.5t-13-8.5L308-492q-12-12-11.5-28t11.5-28q12-12 28.5-12.5T365-549l75 75v-286q0-17 11.5-28.5T480-800q17 0 28.5 11.5T520-760v286l75-75q12-12 28.5-11.5T652-548q11 12 11.5 28T652-492L508-348q-6 6-13 8.5t-15 2.5ZM240-160q-33 0-56.5-23.5T160-240v-80q0-17 11.5-28.5T200-360q17 0 28.5 11.5T240-320v80h480v-80q0-17 11.5-28.5T760-360q17 0 28.5 11.5T800-320v80q0 33-23.5 56.5T720-160H240Z",
      },
      {
        name: "Lists and queue",
        text: "Make your own lists of podcasts and episodes, next to Favorites and Hear later. The queue holds what plays next.",
        icon: "M640-160q-50 0-85-35t-35-85q0-50 35-85t85-35q11 0 21 1.5t19 6.5v-288q0-17 11.5-28.5T720-720h120q17 0 28.5 11.5T880-680q0 17-11.5 28.5T840-640h-80v360q0 50-35 85t-85 35ZM160-320q-17 0-28.5-11.5T120-360q0-17 11.5-28.5T160-400h240q17 0 28.5 11.5T440-360q0 17-11.5 28.5T400-320H160Zm0-160q-17 0-28.5-11.5T120-520q0-17 11.5-28.5T160-560h400q17 0 28.5 11.5T600-520q0 17-11.5 28.5T560-480H160Zm0-160q-17 0-28.5-11.5T120-680q0-17 11.5-28.5T160-720h400q17 0 28.5 11.5T600-680q0 17-11.5 28.5T560-640H160Z",
      },
      {
        name: "Sleep timer and speed",
        text: "Set a sleep timer or a time to stop. Change the playback speed, and skip the start and the end of each episode of a podcast.",
        icon: "M524-40q-84 0-157.5-32t-128-86.5Q184-213 152-286.5T120-444q0-128 72-232t193-146q22-8 41 5.5t18 36.5q-3 85 27 162t90 137q60 60 137 90t162 27q26-1 38.5 17.5T903-305q-44 120-147.5 192.5T524-40Zm0-80q88 0 163-44t118-121q-86-8-163-43.5T504-425q-61-61-97-138t-43-163q-77 43-120.5 118.5T200-444q0 135 94.5 229.5T524-120Zm-20-305Z",
      },
      {
        name: "Android Auto",
        text: "Play your podcasts from the screen of your car.",
        icon: "M240-200v20q0 25-17.5 42.5T180-120q-25 0-42.5-17.5T120-180v-286q0-7 1-14t3-13l75-213q8-24 29-39t47-15h410q26 0 47 15t29 39l75 213q2 6 3 13t1 14v286q0 25-17.5 42.5T780-120q-25 0-42.5-17.5T720-180v-20H240Zm-8-360h496l-42-120H274l-42 120Zm-32 80v200-200Zm100 160q25 0 42.5-17.5T360-380q0-25-17.5-42.5T300-440q-25 0-42.5 17.5T240-380q0 25 17.5 42.5T300-320Zm360 0q25 0 42.5-17.5T720-380q0-25-17.5-42.5T660-440q-25 0-42.5 17.5T600-380q0 25 17.5 42.5T660-320Zm-460 40h560v-200H200v200Z",
      },
      {
        name: "Optional sync",
        text: "Sync subscriptions and play states with gpodder.net or your Nextcloud server.",
        icon: "M240-478q0 45 17 87.5t53 78.5l10 10v-58q0-17 11.5-28.5T360-400q17 0 28.5 11.5T400-360v160q0 17-11.5 28.5T360-160H200q-17 0-28.5-11.5T160-200q0-17 11.5-28.5T200-240h70l-16-14q-52-46-73-105t-21-119q0-94 48-170.5T337-766q14-8 29.5-1t20.5 23q5 15-.5 30T367-691q-58 32-92.5 88.5T240-478Zm480-4q0-45-17-87.5T650-648l-10-10v58q0 17-11.5 28.5T600-560q-17 0-28.5-11.5T560-600v-160q0-17 11.5-28.5T600-800h160q17 0 28.5 11.5T800-760q0 17-11.5 28.5T760-720h-70l16 14q49 49 71.5 106.5T800-482q0 94-48 170.5T623-194q-14 8-29.5 1T573-216q-5-15 .5-30t19.5-23q58-32 92.5-88.5T720-482Z",
      },
    ],
    aside: [
      "Podkast is a modified version of ",
      { text: "podium", href: "https://github.com/aimok04/podium" },
      " by aimok04 and contributors. A podium backup restores in Podkast.",
    ],
  },
  privacy: {
    title: "What leaves your phone",
    intro:
      "Podkast stores your podcasts, lists, history, and settings on your device, and has no server of its own. It connects to these services, and each one gets your IP address:",
    services: [
      {
        name: "Apple Podcasts",
        href: "https://podcasts.apple.com/",
        use: "Search and charts. You can turn this off in the privacy settings.",
        sent: "Your searches, the topic, and the country that you choose",
      },
      {
        name: "Podcast hosts",
        href: "https://github.com/kacigaya/podkast/blob/HEAD/PRIVACY.md",
        use: "Feeds, images, and episodes",
        sent: "Requests to the addresses that your podcasts give",
      },
      {
        name: "Your sync server",
        href: "https://github.com/kacigaya/podkast#sync",
        use: "Sync, only if you turn it on",
        sent: "Your sign-in details, subscriptions, play states, and the name of your device",
      },
      {
        name: "GitHub",
        href: "https://github.com/kacigaya/podkast/releases",
        use: "New versions of the app",
        sent: "Requests for the list of releases and for the update that you accept",
      },
    ],
    outro: ["Read the ", { text: "privacy policy", href: "file:PRIVACY.md" }, " for the details of each service and of Android backups."],
  },
  install: [
    "Open the file. If Android asks, allow installs from your browser or file manager.",
    "Open Podkast. Find a show on the Discover page, or add one with its RSS feed.",
  ],
  closing: "Find your next episode.",
  footer: {
    license: ["Podkast is free software under the ", { text: "GNU GPL, version 3", href: "file:LICENSE" }, "."],
    links: [
      { text: "Source code", href: "repo:" },
      { text: "Privacy policy", href: "file:PRIVACY.md" },
      { text: "All releases", href: "repo:releases" },
    ],
    credits: [
      ["Not affiliated with podium, Apple, gpodder.net, or Nextcloud."],
      ["Typeface: Google Sans Flex, ", { text: "SIL Open Font License 1.1", href: "file:site/app/fonts/OFL.txt" }, "."],
    ],
  },
};
