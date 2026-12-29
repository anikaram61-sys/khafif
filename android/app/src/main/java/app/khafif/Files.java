package app.khafif;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.webkit.MimeTypeMap;
import java.io.File;
import java.io.FileNotFoundException;

public class Files extends ContentProvider {
    static Uri uri(String name) {
        return new Uri.Builder().scheme("content").authority("app.khafif.files").appendPath(name).build();
    }
    static String mime(String name) {
        String ext = name.substring(name.lastIndexOf('.') + 1).toLowerCase();
        String type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
        return type != null ? type : "application/octet-stream";
    }
    // Only plain file names inside the cache folder
    private File file(Uri uri) {
        return new File(getContext().getCacheDir(), new File(uri.getLastPathSegment()).getName());
    }
    @Override public boolean onCreate() { return true; }
    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        return ParcelFileDescriptor.open(file(uri), ParcelFileDescriptor.parseMode(mode));
    }
    @Override public Cursor query(Uri uri, String[] columns, String s, String[] a, String o) {
        if (columns == null) columns = new String[] { OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE };
        MatrixCursor cursor = new MatrixCursor(columns);
        Object[] row = new Object[columns.length];
        for (int n = 0; n < columns.length; n++) {
            if (OpenableColumns.DISPLAY_NAME.equals(columns[n])) row[n] = file(uri).getName();
            if (OpenableColumns.SIZE.equals(columns[n])) row[n] = file(uri).length();
        }
        cursor.addRow(row);
        return cursor;
    }
    @Override public String getType(Uri uri) { return mime(uri.getLastPathSegment()); }
    @Override public Uri insert(Uri uri, ContentValues v) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
