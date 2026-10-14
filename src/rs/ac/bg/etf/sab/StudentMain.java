package rs.ac.bg.etf.sab;

import rs.ac.bg.etf.sab.operations.*;
import rs.ac.bg.etf.sab.student.*;
import rs.ac.bg.etf.sab.tests.TestHandler;
import rs.ac.bg.etf.sab.tests.TestRunner;

public class StudentMain {
    public static void main(String[] args) throws Exception {
// Uncomment and change fallowing lines
        GeneralOperations generalOperations = new dm220049_GeneralOperations();
        GenresOperations genresOperations = new dm220049_GenresOperations();
        MoviesOperations moviesOperations = new dm220049_MoviesOperations();
        RatingsOperations ratingsOperation = new dm220049_RatingsOperations();
        TagsOperations tagsOperations = new dm220049_TagsOperations();
        UsersOperations usersOperations = new dm220049_UsersOperations();
        WatchlistsOperations watchlistsOperations = new dm220049_WatchlistsOperations();

        TestHandler.createInstance(
                genresOperations,
                moviesOperations,
                ratingsOperation,
                tagsOperations,
                usersOperations,
                watchlistsOperations,
                generalOperations);
        TestRunner.runTests();
    }
}