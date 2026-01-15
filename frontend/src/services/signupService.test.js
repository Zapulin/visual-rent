import { signup } from './signupService';
import { userHttp } from './httpService'; 

jest.mock('../services/httpService', () => ({
    userHttp: {
        post: jest.fn(),
    },
}));

describe('signupService', () => {
    const mockUserData = {
        email: 'test@example.com',
        fullName: 'Test User',
        phoneNumber: '123456789',
        password: 'securePassword'
    };
    const SIGNUP_URL = '/users';

    beforeEach(() => {
        userHttp.post.mockClear();
    });

    test('should successfully register a user', async () => {
        const mockApiResponse = { id: 5, message: 'User created' };
        
        userHttp.post.mockResolvedValueOnce({
            status: 201,
            data: mockApiResponse,
        });

        const result = await signup(mockUserData);

        expect(userHttp.post).toHaveBeenCalledTimes(1);
        expect(userHttp.post).toHaveBeenCalledWith(SIGNUP_URL, mockUserData);
        expect(result).toEqual(mockApiResponse);
    });

    test('should throw a generic error when status is not 200', async () => {
        const mockErrorData = { message: 'L\'email ja existeix.' };
        
        userHttp.post.mockResolvedValueOnce({
            status: 400,
            data: mockErrorData,
        });

        await expect(signup(mockUserData)).rejects.toThrow('L\'email ja existeix.');
        
        expect(userHttp.post).toHaveBeenCalledTimes(1);
    });

    test('should throw a default error message if error data has no message', async () => {
        userHttp.post.mockResolvedValueOnce({
            status: 400,
            data: {},
        });

        await expect(signup(mockUserData)).rejects.toThrow('Error al registrar el usuario.');
    });
});