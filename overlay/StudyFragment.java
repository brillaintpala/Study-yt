package org.schabi.newpipe;

import android.app.AlertDialog;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;
import org.schabi.newpipe.extractor.Image;
import org.schabi.newpipe.extractor.Page;
import org.schabi.newpipe.extractor.ServiceList;
import org.schabi.newpipe.extractor.search.SearchExtractor;
import org.schabi.newpipe.extractor.stream.*;
import org.schabi.newpipe.player.playqueue.SinglePlayQueue;
import org.schabi.newpipe.util.NavigationHelper;
import org.schabi.newpipe.util.image.CoilHelper;

public final class StudyFragment extends Fragment {

  private static final int INK = 0xfff7f7f7,
    MUTED = 0xffaaaaaa,
    PANEL = 0xff272727;
  private static final String[] TOPICS = {
    "All",
    "JEE",
    "NEET",
    "Physics",
    "Chemistry",
    "Maths",
    "Biology",
    "Class 10",
    "KEAM",
    "Computer science",
  };
  private final ExecutorService pool = Executors.newFixedThreadPool(2);
  private final Handler ui = new Handler(Looper.getMainLooper());
  private volatile int generation;
  private String query = "JEE one shot",
    shelf = "Home";
  private int topic = 0;
  private GridView grid;
  private LinearLayout chips, nav;
  private TextView status;
  private EditText input;
  private SharedPreferences prefs;
  private final ArrayList<StreamInfoItem> rows = new ArrayList<>();

  private int dp(int n) {
    return Math.round(n * getResources().getDisplayMetrics().density);
  }

  private LinearLayout line(boolean vertical) {
    LinearLayout l = new LinearLayout(requireContext());
    l.setOrientation(vertical ? 1 : 0);
    l.setGravity(Gravity.CENTER_VERTICAL);
    return l;
  }

  private GradientDrawable round(int color, int radius) {
    GradientDrawable bg = new GradientDrawable();
    bg.setColor(color);
    bg.setCornerRadius(dp(radius));
    return bg;
  }

  private TextView text(String label, int size, int color) {
    TextView t = new TextView(requireContext());
    t.setText(label);
    t.setTextSize(size);
    t.setTextColor(color);
    return t;
  }

  private LinearLayout.LayoutParams fill(boolean vertical) {
    return new LinearLayout.LayoutParams(
      vertical ? -1 : 0,
      vertical ? 0 : -1,
      1
    );
  }

  @Override
  public View onCreateView(
    LayoutInflater inflater,
    ViewGroup container,
    Bundle state
  ) {
    prefs = requireContext().getSharedPreferences("study", 0);
    if (state != null) {
      query = state.getString("query", query);
      shelf = state.getString("shelf", shelf);
      topic = state.getInt("topic");
    }
    boolean tablet = getResources().getConfiguration().screenWidthDp >= 600;
    LinearLayout root = line(true),
      bar = line(false),
      body = line(!tablet),
      content = line(true);
    root.setBackgroundColor(0xff0f0f0f);
    root.addView(bar, -1, dp(64));
    root.addView(body, fill(true));
    bar.setPadding(dp(14), 0, dp(14), 0);
    ImageView logo = new ImageView(requireContext());
    logo.setImageResource(R.drawable.study_logo);
    bar.addView(logo, dp(32), dp(32));
    TextView brand = text(" Study Tube  ", tablet ? 22 : 17, INK);
    brand.setTypeface(Typeface.DEFAULT_BOLD);
    brand.setLetterSpacing(-.045f);
    if (tablet) bar.addView(brand);
    loTextView menu = text(" Open ▾", 14, INK);
    menu.setGravity(Gravity.CENTER);
    menu.setContentDescription("Choose player or download app");
    bar.addView(menu, -2, dp(48));
    menu.setOnClickListener(v -> {
      PopupMenu m = new PopupMenu(requireContext(), v);
      for (int j = 0; j < apps.length; j++) m.getMenu().add(
        0,
        j,
        0,
        (j == target ? "✓ " : "") + apps[j]
      );
      m.setOnMenuItemClickListener(item -> {
        target = item.getItemId();
        menu.setText(" " + apps[target].split(" ")[0] + " ▾");
        return true;
      });
      m.show();
    });
    go.setOnClickListener(v -> select(0));
    brand.setOnClickListener(v -> select(0));
    input = new EditText(requireContext());
    input.setSingleLine();
    input.setHint("Search lectures");
    input.setHintTextColor(MUTED);
    input.setTextColor(INK);
    input.setTextSize(15);
    input.setBackground(round(PANEL, 24));
    input.setPadding(dp(18), 0, dp(8), 0);
    input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
    bar.addView(input, new LinearLayout.LayoutParams(0, dp(42), 1));
    ImageButton go = new ImageButton(requireContext());
    go.setImageResource(android.R.drawable.ic_menu_search);
    go.setColorFilter(INK);
    go.setBackgroundColor(0);
    go.setContentDescription("Search");
    bar.addView(go, dp(44), dp(48));
    TextView menu = text(" Open ▾", 14, INK);
    menu.setGravity(Gravity.CENTER);
    menu.setContentDescription("Choose player or download app");
    bar.addView(menu, -2, dp(48));
    menu.setOnClickListener(v -> {
      PopupMenu m = new PopupMenu(requireContext(), v);
      for (int j = 0; j < apps.length; j++) m.getMenu().add(
        0,
        j,
        0,
        (j == target ? "✓ " : "") + apps[j]
      );
      m.setOnMenuItemClickListener(item -> {
        target = item.getItemId();
        menu.setText(" " + apps[target].split(" ")[0] + " ▾");
        return true;
      });
      m.show();
    });
    go.setOnClickListener(v -> {
      String s = input.getText().toString().trim();
      if (s.isEmpty()) return;
      requireContext()
        .getSystemService(InputMethodManager.class)
        .hideSoftInputFromWindow(input.getWindowToken(), 0);
      input.clearFocus();
      topic = -1;
      query = s;
      shelf = "Home";
      load();
    });
    input.setOnEditorActionListener((v, id, event) -> {
      go.performClick();
      return true;
    });
    nav = line(tablet);
    nav.setGravity(Gravity.TOP);
    if (tablet) body.addView(nav, dp(86), -1);
    body.addView(content, fill(!tablet));
    if (!tablet) body.addView(nav, -1, dp(62));
    String[] labels = { "Home", "Saved", "History" };
    String[] icons = { "⌂", "★", "◷" };
    for (int i = 0; i < labels.length; i++) {
      String name = labels[i];
      LinearLayout item = line(true);
      item.setGravity(Gravity.CENTER);
      item.addView(text(icons[i], 23, INK));
      item.addView(text(name, 12, INK));
      item.setOnClickListener(v -> {
        if (name.equals("Home")) select(0);
        else {
          shelf = name;
          load();
        }
      });
      nav.addView(
        item,
        tablet ? new LinearLayout.LayoutParams(-1, dp(82)) : fill(false)
      );
    }
    HorizontalScrollView strip = new HorizontalScrollView(requireContext());
    strip.setHorizontalScrollBarEnabled(false);
    chips = line(false);
    strip.addView(chips);
    content.addView(strip, -1, dp(52));
    for (int i = 0; i < TOPICS.length; i++) {
      final int index = i;
      TextView chip = text(TOPICS[i], 14, INK);
      chip.setGravity(Gravity.CENTER);
      chip.setPadding(dp(15), 0, dp(15), 0);
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(36));
      p.setMargins(dp(9), dp(5), 0, 0);
      chips.addView(chip, p);
      chip.setOnClickListener(v -> select(index));
    }
    status = text("", 15, MUTED);
    status.setGravity(Gravity.CENTER);
    status.setPadding(dp(12), dp(12), dp(12), dp(12));
    content.addView(status, -1, -2);
    status.setOnClickListener(v -> {
      if (feed != null && !feed.busy) {
        feed.paused = false;
        feed.more();
      }
    });
    grid = new GridView(requireContext());
    grid.setPadding(dp(10), 0, dp(10), dp(72));
    grid.setClipToPadding(false);
    grid.setHorizontalSpacing(dp(16));
    grid.setVerticalSpacing(dp(20));
    grid.setNumColumns(
      tablet
        ? Math.max(
            2,
            (getResources().getConfiguration().screenWidthDp - 86) / 285
          )
        : 1
    );
    grid.setAdapter(new Cards());
    grid.setOnScrollListener(
      new AbsListView.OnScrollListener() {
        public void onScrollStateChanged(AbsListView view, int state) {}

        public void onScroll(
          AbsListView view,
          int first,
          int visible,
          int count
        ) {
          if (
            feed != null && count > 0 && first + visible + 5 >= count
          ) feed.more();
        }
      }
    );
    content.addView(grid, fill(true));
    if (topic < 0) input.setText(query);
    load();
    return root;
  }

  private void select(int i) {
    topic = i;
    input.setText("");
    shelf = "Home";
    query =
      i == 0
        ? "JEE one shot"
        : TOPICS[i] +
          (i >= 3 && i <= 5 ? " JEE" : "") +
          (i == 6 ? " NEET" : "") +
          (i == 9 ? " lectures" : " one shot");
    load();
  }

  private void load() {
    int ticket = ++generation;
    boolean home = shelf.equals("Home");
    for (int i = 0; i < nav.getChildCount(); i++) nav
      .getChildAt(i)
      .setBackground(
        round(i == (home ? 0 : shelf.equals("Saved") ? 1 : 2) ? PANEL : 0, 18)
      );
    for (int i = 0; i < TOPICS.length; i++) {
      TextView t = (TextView) chips.getChildAt(i);
      boolean on = home && topic == i;
      t.setBackground(round(on ? INK : PANEL, 9));
      t.setTextColor(on ? Color.BLACK : INK);
    }
    feed = null;
    grid.setSelection(0);
    if (!home) {
      input.setText("");
      display(read(shelf), "No lectures here yet");
      return;
    }
    display(List.of(), "Finding lectures…");
    feed = new Feed(
      ticket,
      topic == 0
        ? new String[] {
            query,
            "NEET biology one shot",
            "class 12 maths lecture",
            "university lectures",
          }
        : new String[] { query }
    );
    feed.more();
  }

  private Feed feed;

  private final class Feed {

    final int ticket;
    final String[] terms;
    final SearchExtractor[] searches;
    final Page[] pages;
    final boolean[] ended;
    final Set<String> seen = new HashSet<>();
    int current;
    boolean busy, paused;

    Feed(int ticket, String[] terms) {
      this.ticket = ticket;
      this.terms = terms;
      searches = new SearchExtractor[terms.length];
      pages = new Page[terms.length];
      ended = new boolean[terms.length];
    }

    void more() {
      if (busy || paused || ticket != generation) return;
      int n = 0;
      while (ended[current] && n++ < terms.length)
        current = (current + 1) % terms.length;
      if (ended[current]) {
        if (rows.isEmpty()) message("No videos found");
        return;
      }
      busy = true;
      int slot = current;
      pool.execute(() -> {
        if (ticket != generation) return;
        try {
          SearchExtractor x = searches[slot];
          if (x == null) {
            x = ServiceList.YouTube.getSearchExtractor(terms[slot]);
            x.fetchPage();
            searches[slot] = x;
          }
          var part =
            pages[slot] == null ? x.getInitialPage() : x.getPage(pages[slot]);
          List<StreamInfoItem> add = new ArrayList<>();
          for (Object item : part.getItems())
            if (
              item instanceof StreamInfoItem v &&
              v.getStreamType() == StreamType.VIDEO_STREAM &&
              seen.add(v.getUrl())
            ) add.add(v);
          boolean done =
            !part.hasNextPage() ||
            Objects.equals(pages[slot], part.getNextPage());
          pages[slot] = part.getNextPage();
          ui.post(() -> {
            if (ticket != generation) return;
            ended[slot] = done;
            current = (slot + 1) % terms.length;
            busy = false;
            status.setVisibility(View.GONE);
            rows.addAll(add);
            ((BaseAdapter) grid.getAdapter()).notifyDataSetChanged();
            if (add.isEmpty()) more();
          });
        } catch (Exception e) {
          ui.post(() -> {
            if (ticket != generation) return;
            busy = false;
            paused = true;
            message("Couldn’t load videos · Tap to retry");
          });
        }
      });
    }
  }

  private void message(String s) {
    status.setText(s);
    status.setVisibility(View.VISIBLE);
  }

  private static final String[] apps = {
    "NewPipe (built in)",
    "PipePipe",
    "LibreTube",
    "Grayjay",
    "Seal (download)",
  };
  private static final String[] packages = {
    "",
    "InfinityLoop1309.NewPipeEnhanced",
    "com.github.libretube",
    "com.futo.platformplayer",
    "com.junkfood.seal",
  };
  private int target;
  private String apiKey = "";
  private final Map<String, Boolean> reviewed = new HashMap<>();

  private void decide(StreamInfoItem v) {
    Boolean verdict = reviewed.get(v.getUrl());
    boolean ok =
      verdict != null
        ? verdict
        : LectureModel.score(
            v.getName(),
            v.getShortDescription(),
            v.getDuration()
          ) > 0;
    if (!ok) {
      new AlertDialog.Builder(requireContext())
        .setTitle("Playback blocked")
        .setMessage("This video wasn’t identified as an academic lesson.")
        .setNegativeButton("Don’t play", null)
        .setPositiveButton("Revise", (d, i) -> revise(v))
        .show();
      return;
    }
    if (target == 0) NavigationHelper.playOnMainPlayer(
      (AppCompatActivity) requireActivity(),
      new SinglePlayQueue(v)
    );
    else {
      Intent intent =
        target == 4
          ? new Intent(Intent.ACTION_SEND)
              .setType("text/plain")
              .putExtra(Intent.EXTRA_TEXT, v.getUrl())
          : new Intent(Intent.ACTION_VIEW, Uri.parse(v.getUrl()));
      try {
        startActivity(intent.setPackage(packages[target]));
      } catch (ActivityNotFoundException | SecurityException e) {
        Toast.makeText(
          requireContext(),
          "Install " + apps[target] + " or choose another app",
          Toast.LENGTH_LONG
        ).show();
        return;
      }
    }
    if (target != 4) remember("History", v, false);
  }

  private void revise(StreamInfoItem v) {
    EditText key = new EditText(requireContext());
    key.setInputType(129);
    key.setHint(apiKey.isEmpty() ? "NVIDIA API key" : "Using session key");
    if (Build.VERSION.SDK_INT >= 26) key.setImportantForAutofill(
      View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
    );
    new AlertDialog.Builder(requireContext())
      .setTitle("Revise with NVIDIA AI")
      .setMessage(
        "Send title, description excerpt and duration to NVIDIA? Your key stays in memory for this session. Account limits or charges may apply."
      )
      .setView(key)
      .setNegativeButton("Cancel", null)
      .setPositiveButton("Review", (dialog, which) -> {
        String entered = key.getText().toString().trim();
        if (!entered.isEmpty()) apiKey = entered;
        String token = apiKey;
        if (token.isEmpty()) {
          Toast.makeText(requireContext(), "NVIDIA key required", 0).show();
          return;
        }
        int ticket = generation;
        Toast.makeText(requireContext(), "Reviewing…", 0).show();
        pool.execute(() -> {
          try {
            boolean allowed = Review.check(
              token,
              v.getName(),
              v.getShortDescription(),
              v.getDuration()
            );
            ui.post(() -> {
              if (ticket != generation) return;
              reviewed.put(v.getUrl(), allowed);
              new AlertDialog.Builder(requireContext())
                .setTitle(
                  allowed
                    ? "Academic · Tap video to open"
                    : "Not academic · Playback blocked"
                )
                .setMessage(v.getName())
                .setPositiveButton("OK", null)
                .show();
            });
          } catch (Exception e) {
            ui.post(() -> {
              if (ticket == generation) Toast.makeText(
                requireContext(),
                "Review unavailable. Check key, quota or network. Decision unchanged.",
                1
              ).show();
            });
          }
        });
      })
      .show();
  }

  private String date(StreamInfoItem v) {
    var d = v.getUploadDate();
    if (d != null) return (
      (d.isApproximation() ? "≈ " : "") + d.offsetDateTime().toLocalDate()
    );
    String label = v.getTextualUploadDate();
    return label == null || label.isEmpty() ? "Date unavailable" : label;
  }

  private void display(List<StreamInfoItem> list, String empty) {
    rows.clear();
    rows.addAll(list);
    status.setText(empty);
    status.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    ((BaseAdapter) grid.getAdapter()).notifyDataSetChanged();
  }

  private List<StreamInfoItem> read(String key) {
    List<StreamInfoItem> items = new ArrayList<>();
    try {
      JSONArray data = new JSONArray(prefs.getString(key, "[]"));
      for (int i = 0; i < data.length(); i++) {
        JSONArray a = data.getJSONArray(i);
        StreamInfoItem v = new StreamInfoItem(
          ServiceList.YouTube.getServiceId(),
          a.getString(0),
          a.getString(1),
          StreamType.VIDEO_STREAM
        );
        v.setUploaderName(a.getString(2));
        v.setDuration(a.getLong(3));
        v.setTextualUploadDate(a.optString(5));
        v.setShortDescription(a.optString(6));
        if (!a.optString(4).isEmpty()) v.setThumbnails(
          List.of(
            new Image(a.getString(4), -1, -1, Image.ResolutionLevel.UNKNOWN)
          )
        );
        items.add(v);
      }
    } catch (JSONException ignored) {}
    return items;
  }

  private void remember(String key, StreamInfoItem video, boolean remove) {
    List<StreamInfoItem> list = read(key);
    list.removeIf(v -> v.getUrl().equals(video.getUrl()));
    if (!remove) list.add(0, video);
    JSONArray data = new JSONArray();
    for (StreamInfoItem v : list) {
      JSONArray a = new JSONArray()
        .put(v.getUrl())
        .put(v.getName())
        .put(v.getUploaderName())
        .put(v.getDuration());
      if (!v.getThumbnails().isEmpty()) a.put(
        v
          .getThumbnails()
          .get(v.getThumbnails().size() - 1)
          .getUrl()
      );
      if (a.length() == 4) a.put("");
      a.put(date(v)).put(v.getShortDescription());
      data.put(a);
      if (data.length() >= 100) break;
    }
    prefs.edit().putString(key, data.toString()).apply();
  }

  private final class Cards extends BaseAdapter {

    public int getCount() {
      return rows.size();
    }

    public StreamInfoItem getItem(int i) {
      return rows.get(i);
    }

    public long getItemId(int i) {
      return i;
    }

    public View getView(int i, View old, ViewGroup parent) {
      StreamInfoItem v = getItem(i);
      Card holder = old == null ? new Card() : (Card) old.getTag();
      holder.bind(v);
      return holder.card;
    }

    final class Card {

      final LinearLayout card = line(true);
      final TextView time, title, star, channel, upload;
      final ImageView thumb;
      StreamInfoItem video;

      Card() {
        card.setTag(this);
        FrameLayout cover = new FrameLayout(requireContext()) {
          protected void onMeasure(int w, int h) {
            super.onMeasure(
              w,
              MeasureSpec.makeMeasureSpec(
                (MeasureSpec.getSize(w) * 9) / 16,
                MeasureSpec.EXACTLY
              )
            );
          }
        };
        cover.setBackground(round(PANEL, 13));
        cover.setClipToOutline(true);
        card.addView(cover, -1, -2);
        thumb = new ImageView(requireContext());
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        cover.addView(thumb, -1, -1);
        time = text("", 12, INK);
        time.setBackground(round(0xdd000000, 4));
        time.setPadding(dp(5), dp(2), dp(5), dp(2));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
          -2,
          -2,
          Gravity.BOTTOM | Gravity.END
        );
        p.setMargins(0, 0, dp(7), dp(7));
        cover.addView(time, p);
        LinearLayout meta = line(false);
        meta.setPadding(0, dp(9), 0, 0);
        card.addView(meta, -1, -2);
        title = text("", 15, INK);
        title.setLines(2);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setTypeface(Typeface.create("sans-serif-medium", 0));
        meta.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        star = text("", 24, INK);
        star.setGravity(Gravity.CENTER);
        meta.addView(star, dp(44), dp(46));
        channel = text("", 13, MUTED);
        channel.setSingleLine();
        card.addView(channel, -1, -2);
        LinearLayout bottom = line(false);
        upload = text("", 12, MUTED);
        bottom.addView(upload, new LinearLayout.LayoutParams(0, -2, 1));
        TextView review = text("Revise", 13, 0xff82bfff);
        review.setGravity(Gravity.CENTER);
        bottom.addView(review, dp(68), dp(40));
        card.addView(bottom, -1, -2);
        review.setOnClickListener(b -> revise(video));
        card.setOnClickListener(b -> decide(video));
      }

      void bind(StreamInfoItem v) {
        if (video != v) {
          video = v;
          CoilHelper.INSTANCE.loadThumbnail(thumb, v.getThumbnails());
          title.setText(v.getName());
          channel.setText(v.getUploaderName());
          upload.setText(date(v));
          time.setText(
            v.getDuration() > 0
              ? android.text.format.DateUtils.formatElapsedTime(v.getDuration())
              : "—"
          );
        }
        boolean saved = prefs
          .getString("Saved", "[]")
          .contains(JSONObject.quote(v.getUrl()));
        star.setText(saved ? "★" : "☆");
        star.setContentDescription(saved ? "Unsave" : "Save");
        star.setOnClickListener(b -> {
          remember("Saved", v, saved);
          if (shelf.equals("Saved")) rows.remove(v);
          notifyDataSetChanged();
          if (rows.isEmpty()) message("No lectures here yet");
        });
      }
    }
  }

  @Override
  public void onSaveInstanceState(Bundle b) {
    super.onSaveInstanceState(b);
    b.putString("query", query);
    b.putString("shelf", shelf);
    b.putInt("topic", topic);
  }

  @Override
  public void onDestroyView() {
    generation++;
    super.onDestroyView();
  }

  @Override
  public void onDestroy() {
    pool.shutdownNow();
    super.onDestroy();
  }
}
