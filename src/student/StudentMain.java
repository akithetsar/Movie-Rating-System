package student;

import rs.ac.bg.etf.sab.operations.*;
import rs.ac.bg.etf.sab.tests.TestHandler;
import rs.ac.bg.etf.sab.tests.TestRunner;

public class StudentMain {
    public static void main(String[] args) throws Exception {
// Uncomment and change fallowing lines
        GeneralOperations generalOperations = new aa220216_GeneralOperations();
        GenresOperations genresOperations = new aa220216_GenresOperations();
        MoviesOperations moviesOperations = new aa220216_MoviesOperations();
        RatingsOperations ratingsOperation = new aa220216_RatingsOperations();
        TagsOperations tagsOperations = new aa220216_TagsOperations();
        UsersOperations usersOperations = new aa220216_UsersOperations();
        WatchlistsOperations watchlistsOperations = new aa220216_WatchlistsOperations();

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