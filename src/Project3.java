import com.sun.security.jgss.GSSUtil;

import java.sql.*;
import java.util.Properties;

public class Project3 {

	/**
	 * Object that stores the connection to the database
	 */
    private Connection conn;
    
 /**
  * This constructor should create and initialize the connection to the database. 
  * @param username the mysql username
  * @param password the mysql password
  * @param schema the mysql schema
  */
    public Project3(String username, String password, String schema) {
	    // using the provided parameters
        try {
            Properties info = new Properties();
            //set the username and password appropriately
            info.put("user", username);
            info.put("password", password);
            //connect to the database
            conn = DriverManager.getConnection("jdbc:mysql://CSDB1901/" + schema, info);
        } catch (SQLException e) {
            System.out.println("SQL ConnectionError: " + e.getMessage());
        }
    }

    /**  This method implements:
     * List all projects: Display for each project, its description,
     * the name of the organization(s) that host it and the name of its first category.
     * Outputs: a table containing for each project, its description, the name of the organization(s)
     *  that host it and the name of its first category.
     *  @param none.
     *  @return none.
     */
    public void listAllProjects() {
//        select project.description, organization.name as 'host', category.name as 'category'
//        from project join hosts using (projID)
//        join organization using (OrgNo)
//        join projectcat using (projID)
//        join category using (catID)
//        where ranking = 1;
        try {
            PreparedStatement pstmt = conn.prepareStatement(
                    "select projID, project.description, organization.name as 'host', category.name as 'category'"+
                    "from project join hosts using (projID)"+
                    "join organization using (OrgNo)"+
                    "join projectcat using (projID)"+
                    "join category using (catID)"+
                    "where ranking = 1;");
            ResultSet rst = pstmt.executeQuery();
//            ResultSetMetaData rsmd = rst.getMetaData();
//            for (int i = 0; i < rsmd.getColumnCount(); i++) {
//                System.out.print(rsmd.getColumnName(i + 1) + "\t\t");
//            }
            System.out.println("All projects:");
            int pastID = -1;
            int projID;
            String description = "";
            String hosts = "";
            String category = "";
            while (rst.next()) {
                projID = rst.getInt("projID");
                if (pastID == projID) {
                    hosts += ", " + rst.getString("host");
                } else {
                    if (description != "") { System.out.println("description: " + description +
                            " \thost(s): " + hosts + " \tcategory: " + category); }
                    description = rst.getString("description");
                    hosts = rst.getString("host");
                    category = rst.getString("category");
                    pastID = projID;
                }
            }
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        }
    }

    /**  This method implements: Find project by date: Find the projects (all attributes of project)
     * that start on a particular date.
     * Outputs: displays all the project attributes in a table format.
     * Error handling: print an error message if the date inputted is not valid.
     * @param date: a string.
     */
    public void findProjectByDate(String date) throws SQLException {
        System.out.println("Projects on " + date);

        PreparedStatement pstmt = conn.prepareStatement("" +
                "SELECT * FROM project WHERE startingDate = ?");
        pstmt.setString(1, date);

        try {
            ResultSet rst = pstmt.executeQuery();

            while(rst.next()){
                int projID = rst.getInt(1);
                String description = rst.getString(2);
                Date startingDate = rst.getDate(3);
                Date endDate = rst.getDate(4);
                String location = rst.getString(5);
                int nVolNeeded = rst.getInt(6);
                String status = rst.getString(7);

                System.out.printf("projID: %d description: %s startingDate: %s endDate: %s " +
                                "location: %s nVolNeeded: %d status: %s\n", projID, description, startingDate.toString(), endDate.toString(),
                        location, nVolNeeded, status);
            }
        } catch (SQLException e) { //Will only trigger if the date is not valid;=ly formatted
            System.out.println("SQL Error: " + e.getMessage());
        }
    }

    /** Search by category: Display all the project IDs and descriptions of projects that belong to
     * the specified category.
     * Error handling: print an error message if the category cannot be found.
     * @param name of the category as  .
     */
    public void searchByCategory(String name) {
//        select projID, description from project where projID in (
//                select projID from projectcat where catID = (
//                select catID from category where name like 'name'));
        try {
            PreparedStatement pstmt = conn.prepareStatement("select catID from category where name like ?;");
            pstmt.setString(1, name);
            ResultSet rst = pstmt.executeQuery();
            if(!rst.next()) { System.out.println("No category with name \"" + name + "\""); return; }
            pstmt = conn.prepareStatement("select projID, description from project where projID in " +
                    "(select projID from projectcat where catID in (select catID from category where name like ?));");
            pstmt.setString(1, name);
            rst = pstmt.executeQuery();
            ResultSetMetaData rsmd = rst.getMetaData();
            System.out.println("Listing projects in \"" + name + "\"");
            for (int i = 0; i < rsmd.getColumnCount(); i++) {
                System.out.print(rsmd.getColumnName(i + 1) + "\t\t");
            }
            System.out.println();
            while (rst.next()) {
                int projID = rst.getInt("projID");
                String description = rst.getString("description");
                //System.out.println("projID: " + projID + "\tdescription: " + description);
                System.out.println(projID + "\t\t" + description);
            }
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        }
    }

    /** Search by keywords: Display all the project IDs and descriptions of
     * projects whose description matches the keywords entered.
     * Outputs: displays project IDs and descriptions of projects whose description matches the keywords entered
     * Action: using a single SQL query, this method searches the database for the requested data.
     * Error handling: print an error message if there are no projects that match the keywords.
     *
     * @param keywords one or more keywords as  .
	 */
    public void searchByKeywords(String[] keywords) {
        System.out.println("Projects that match any keyword given:");

        try{
            String command = "";
            for (int i = 0; i < keywords.length; i++){
                if (i == 0){
                    command += "description like '%" + keywords[i] + "%'";
                }
                else{
                    command += " or description like '%" + keywords[i] + "%'";
                }
            }

            PreparedStatement pstmt = conn.prepareStatement(""+
                    "select projID, description from project where " + command);

            ResultSet rst = pstmt.executeQuery();

            boolean isEmpty = rst.next();
            if (!isEmpty){
                throw new SQLException("No projects matched any of the keywords given");
            }

            while (isEmpty){
                int projID = rst.getInt(1);
                String description = rst.getString(2);

                System.out.printf("projID: %d description: %s\n", projID, description);
                isEmpty = rst.next();
            }

        } catch (SQLException e){
            System.out.println("SQL Error: " + e.getMessage());
        }

    }

    /** Change the duration of a timeslot: change the duration of a timeslot to a new value.
     * Outputs: displays a message that the duration was changed. Returns true if successful, false otherwise
     * Action: updates the duration of the specified timeslot in the database
     * Error handling: print an error message if the timeslot cannot be found.
     * @param projID: project ID
     * @param date: date of timeslot
     * @param time: starting time of timeslot
     * @param newDuration: new duration as inputted from the user.
     */
    public boolean changeDuration(int projID, String date, String time, int newDuration) {
        //update timeslot set duration = ? where (projID = ? and day = ? and startingTime = ?)
        System.out.println("Updating timeslot...");
        try {
            PreparedStatement pstmt = conn.prepareStatement(
                    "update timeslot set duration = ? where (projID = ? and day = ? and startingTime = ?);");
            pstmt.setInt(1, newDuration);
            pstmt.setInt(2, projID);
            pstmt.setString(3, date);
            pstmt.setString(4, time);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
            return false;
        }
        System.out.println("done");
        return true;
    }

    /** Volunteer for a timeslot: this method allows the user to volunteer for a timeslot.
     * Outputs: displays a message that the sign up was complete/incomplete.
     * Action: this method has two actions:
     * Make sure that the timeslot is available: It should check if the status of the project is 'open' and then compare the number of volunteers registered to the number of volunteers needed for the timeslot. If more volunteers are needed for this timeslot, then proceed to Action ii. Otherwise, display a message notifying the volunteer that this timeslot is fulfilled.
     * Insert the necessary data into the database.
     * Error handling: print an error message if the timeslot cannot be found or the volunteer ID cannot be found.
     * @param projID ID
     * @param date of timeslot
     * @param time time of timeslot
     * @param VolID ID as inputted from the user.
     */
    public boolean volunteer (int projID, String date, String time, int VolID) throws SQLException {
        //If the project isn't open
        if (!projectIsOpen(projID, date, time)){
            System.out.println("The project is not open");
            return false;
        }

        //If the project is fully booked
        if (projectIsFull(projID)){
            System.out.println("The project is fully booked");
            return false;
        }

        try{
            insertIntoProjVolunteers(VolID, projID, date, time);
            return true;
        } catch(SQLException e){
            System.out.println("SQL Exception: " + e.getMessage());
            return false;
        }
    }

    //Returns true if the project "open". False if it is "past" or an error occurred
    private boolean projectIsOpen(int projID, String date, String time)  {
        try{
            PreparedStatement pstmt = conn.prepareStatement(""+
                    "select status from timeslot join project using (projID) " +
                    "where projID = ? and Day = ? and startingTime = ?;");

            pstmt.setInt(1, projID);
            pstmt.setString(2, date);
            pstmt.setString(3, time);

            ResultSet rst = pstmt.executeQuery();
            rst.next();
            if (rst.getString(1).equals("open")){
                return true;
            }
            else{
                return false;
            }
        } catch(SQLException e){
            System.out.println("SQL Error: " + e.getMessage());
            return false;
        }
    }

    //Returns true if the project is full (no more volunteers needed). False if the project still has room or sql error
    private boolean projectIsFull(int projID) throws SQLException {
        try{
            PreparedStatement pstmt = conn.prepareStatement("" +
                    "select (nVolNeeded - coalesce(nVolRegistered, 0)) from project " +
                    "left join (select projID, count(distinct VolID) as 'nVolRegistered' from ProjVolunteers group by projID) as TT " +
                    "using (projID) where projID = ?;");

            pstmt.setInt(1, projID);
            ResultSet rst = pstmt.executeQuery();
            rst.next();

            return rst.getInt(1) == 0;
        } catch(SQLException e){
            System.out.println("SQL Error: " + e.getMessage());
            return false;
        }
    }

    private void insertIntoProjVolunteers(int VolID, int projID, String date, String time) throws SQLException {
        PreparedStatement pstmt = conn.prepareStatement("" +
                "insert into ProjVolunteers values(?, ?, ?, ?);");
        pstmt.setInt(1, VolID);
        pstmt.setInt(2, projID);
        pstmt.setString(3, date);
        pstmt.setString(4, time);

        int rows = pstmt.executeUpdate();
    }

    /** Add a project: the user needs to specify the information about the project.
     * Then, the application adds the new project to the database.
     * Output: a confirmation message when the project has been inserted
     * Action: this method inserts the project into the database. There are multiple insertions and queries as part of this method. You can use helper methods to split up the work.
     * Error handling: print an error message if the enddate is earlier than startingDate or if startingDate is earlier than today's date.
     * @param Organization number
     ** NOTE: projID is calculated by the application (increment the current highest projID in the database by 1)
     * @param description
     * @param startingDate
     * @param endDate
     * @param location
     * @param number of volunteers needed
     */

    public boolean addProject(int orgNo, String description, String startingDate, String endDate, String location, int nVolunteers) {
    	//insert into project values((select max(projID) from project) + 1, ?, ?, ?, ?, ?, 'open');
        //insert into hosts values(?, (select max(projID) from project));
        System.out.println("Inserting project...");
        if (startingDate.compareTo(endDate) > 0) {
            System.out.println("end date before start");
            return false;
        }
        try {
            PreparedStatement pstmt = conn.prepareStatement("select max(projID) from project;");
            ResultSet rst = pstmt.executeQuery();
            rst.next();
            int newID = rst.getInt(1) + 1;
            pstmt = conn.prepareStatement(
                    "insert into project values(?, ?, ?, ?, ?, ?, 'open');");
            pstmt.setInt(1, newID);
            pstmt.setString(2, description);
            pstmt.setString(3, startingDate);
            pstmt.setString(4, endDate);
            pstmt.setString(5, location);
            pstmt.setInt(6, nVolunteers);
            pstmt.executeUpdate();
            pstmt = conn.prepareStatement(
                    "insert into hosts values(?, ?);");
            pstmt.setInt(1, orgNo);
            pstmt.setInt(2, newID);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
            return false;
        }
        System.out.println("done");
        return true;
    }
    /**
     * This method implements the functionality necessary to exit the application:
     * this should allow the user to cleanly exit the application properly.
     * This should close the connection and any prepared statements.
     */
    public void exitApplication() throws SQLException {
        if (conn != null){
            conn.close();
        }
    }
    /**
     * This is the main method that should test all the methods above.
     * It is sufficient to call each method above once.  This method should not throw any exceptions.
     */

	public static void main(String[] args) throws SQLException {

        // replace XXXXXX with your student_id, note schema name must match with the schema name in the backend server
		Project3 db = new Project3("u277204", "p277204", "schema277204_project");
		//Project3 db = new Project3("u274000", "p274000", "schema274000_project");

		//db.listAllProjects();

		//db.findProjectByDate("2020-02-09");
		
		//db.searchByCategory("service");
		
		//String[] stuff = {"gcc", "ayugdahd; select * from timeslot"};
		
		//db.searchByKeywords(stuff);
		
		//db.changeDuration(2212, "2021-10-24", "10:00:00", 7 );

		db.volunteer(2211, "2022-02-09","14:00:00", 5555);
        //db.volunteer(2211, "20222-02-09","14:00:00", 5688);
		
		//db.addProject(10001, "Christmas Potluck", "2024-12-24", "2024-12-25", "MAPS", 25);
		
		db.exitApplication();
	}
}
