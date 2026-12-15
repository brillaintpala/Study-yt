from pathlib import Path
import shutil,sys
app=Path(sys.argv[1])/'app'
main=app/'src/main'
java=main/'java/org/schabi/newpipe'
def patch(path,old,new):
    text=path.read_text()
    assert old in text,old
    path.write_text(text.replace(old,new))
for file in Path('overlay').glob('*.java'): shutil.copy(file,java/file.name)
shutil.copy('src/main/res/drawable/logo.xml',main/'res/drawable/study_logo.xml')
gradle=app/'build.gradle.kts'
patch(gradle,'applicationId = NEWPIPE_APPLICATION_ID_OLD','applicationId = "in.studytube.nativeapp"')
patch(gradle,'"app_name", "NewPipe"','"app_name", "Study Tube"')
patch(gradle,'        release {','        release {\n            signingConfig = signingConfigs.getByName("debug")')
manifest=main/'AndroidManifest.xml'
patch(manifest,'@mipmap/ic_launcher"','@drawable/study_logo"')
patch(manifest,'android:name=".RouterActivity"','android:name=".RouterActivity" android:enabled="false"')
patch(java/'util/NavigationHelper.java','new MainFragment()','new org.schabi.newpipe.StudyFragment()')
patch(java/'MainActivity.java','fragment instanceof MainFragment','fragment instanceof StudyFragment')
patch(java/'MainActivity.java','DrawerLayout.LOCK_MODE_UNDEFINED','DrawerLayout.LOCK_MODE_LOCKED_CLOSED')
patch(java/'MainActivity.java','setSupportActionBar(toolbarLayoutBinding.toolbar);','setSupportActionBar(toolbarLayoutBinding.toolbar);\n        toolbarLayoutBinding.getRoot().setVisibility(View.GONE);')
patch(java/'player/helper/PlayerHelper.java','return getPreferences(context)\n                .getBoolean(context.getString(R.string.auto_queue_key), false);','return false;')
detail=java/'fragments/detail/VideoDetailFragment.java'
for flag,key in [('showRelatedItems','show_next_video_key'),('showComments','show_comments_key')]:
    patch(detail,f'{flag} = prefs.getBoolean(getString(R.string.{key}), true);',flag+' = false;')
    patch(detail,flag+' = sharedPreferences.getBoolean(key, true);',flag+' = false;')
patch(detail,'NavigationHelper.openChannelFragment(getFM(), currentInfo.getServiceId(),\n                    subChannelUrl, subChannelName);','android.widget.Toast.makeText(requireContext(), "Channel browsing is off in Study Tube", 0).show();')
patch(main/'res/layout/activity_main.xml','android:layout_marginTop="?attr/actionBarSize"','android:layout_marginTop="0dp"')
