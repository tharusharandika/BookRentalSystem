package service.impl;

import model.Customer;
import repository.CustomerRepository;
import repository.impl.CustomerRepositoryImpl;
import service.CustomerManagementService;
import java.util.List;

public class CustomerManagementServiceImpl implements CustomerManagementService {
    private final CustomerRepository customerRepository = new CustomerRepositoryImpl();

    @Override
    public boolean saveCustomer(Customer customer) { return customerRepository.save(customer); }
    @Override
    public boolean updateCustomer(Customer customer) { return customerRepository.update(customer); }
    @Override
    public boolean deleteCustomer(Long id) { return customerRepository.delete(id); }
    @Override
    public Customer getCustomerById(Long id) { return customerRepository.findById(id); }
    @Override
    public List<Customer> getAllCustomers() { return customerRepository.findAll(); }
}