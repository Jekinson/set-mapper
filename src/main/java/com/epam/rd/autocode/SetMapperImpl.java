package com.epam.rd.autocode;

import com.epam.rd.autocode.domain.Employee;
import com.epam.rd.autocode.domain.FullName;
import com.epam.rd.autocode.domain.Position;

import java.math.BigInteger;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class SetMapperImpl implements SetMapper<Set<Employee>>{

    @Override
    public Set<Employee> mapSet(ResultSet resultSet) {
        Set<Employee> set = new HashSet<>();
        try {
            while (resultSet.next()){
                Employee employee = getEmployee(resultSet);
                set.add(employee);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return set;
    }

    private FullName getFullName(String firstName, String lastName, String middleName){
        return new FullName(firstName, lastName, middleName);
    }


    private Employee getEmployee(ResultSet resultSet){
        try {
            int managerId = resultSet.getInt(6);
            Employee manager = getManager(resultSet, managerId);
            return new Employee(
                    BigInteger.valueOf(resultSet.getInt(1)),
                    getFullName(resultSet.getString(2),
                            resultSet.getString(3),
                            resultSet.getString(4)),
                    Position.valueOf(resultSet.getString(5)),
                    resultSet.getDate(7).toLocalDate(),
                    resultSet.getBigDecimal(8),
                    manager
            );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Employee getManager(ResultSet resultSet, int managerId){
        Employee manager = null;
        int currentRow;
        try {
            currentRow = resultSet.getRow();
            resultSet.beforeFirst();
            while (resultSet.next()){
                if (resultSet.getInt(1) == managerId){
                    manager = getEmployee(resultSet);
                    break;
                }
            }
            resultSet.absolute(currentRow);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return manager;
    }
}
