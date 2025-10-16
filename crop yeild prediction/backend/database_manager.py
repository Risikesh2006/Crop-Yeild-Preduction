"""
Robust MySQL Database Manager for Crop Prediction Application
Handles connections, cursors, and error management safely
"""

import mysql.connector
from mysql.connector import Error, pooling
import os
from dotenv import load_dotenv
import logging
from contextlib import contextmanager
from typing import Optional, Dict, Any, List, Tuple
import threading

# Load environment variables
load_dotenv()

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

class DatabaseManager:
    """
    Robust database manager with connection pooling and error handling
    """
    
    def __init__(self):
        self.connection_pool = None
        self._local = threading.local()
        self._initialize_pool()
    
    def _initialize_pool(self):
        """Initialize connection pool"""
        try:
            # Database configuration from environment
            db_config = {
                'host': os.getenv('MYSQL_HOST', 'localhost'),
                'user': os.getenv('MYSQL_USER', 'root'),
                'password': os.getenv('MYSQL_PASSWORD', 'password'),
                'database': os.getenv('MYSQL_DATABASE', 'crop_prediction_db'),
                'port': int(os.getenv('MYSQL_PORT', '3306')),
                'charset': 'utf8mb4',
                'collation': 'utf8mb4_unicode_ci',
                'autocommit': True,
                'raise_on_warnings': True,
                'use_unicode': True,
                'sql_mode': 'TRADITIONAL'
            }
            
            # Create connection pool
            self.connection_pool = pooling.MySQLConnectionPool(
                pool_name="crop_prediction_pool",
                pool_size=10,  # Maximum number of connections
                pool_reset_session=True,
                **db_config
            )
            
            logger.info("✅ Database connection pool initialized successfully")
            
        except Error as e:
            logger.error(f"❌ Failed to initialize database pool: {e}")
            raise
    
    def test_connection(self) -> bool:
        """
        Test database connection
        Returns: True if connection successful, False otherwise
        """
        try:
            connection = self.connection_pool.get_connection()
            if connection.is_connected():
                logger.info("✅ Database connection test successful")
                connection.close()
                return True
            else:
                logger.error("❌ Database connection test failed")
                return False
        except Error as e:
            logger.error(f"❌ Database connection test error: {e}")
            return False
    
    @contextmanager
    def get_connection(self):
        """
        Context manager for database connections
        Automatically handles connection acquisition and cleanup
        """
        connection = None
        try:
            # Get connection from pool
            connection = self.connection_pool.get_connection()
            
            # Verify connection is alive
            if not connection.is_connected():
                connection.reconnect()
            
            logger.debug("🔗 Database connection acquired")
            yield connection
            
        except Error as e:
            logger.error(f"❌ Database connection error: {e}")
            if connection:
                connection.rollback()
            raise
        finally:
            if connection and connection.is_connected():
                connection.close()
                logger.debug("🔗 Database connection released")
    
    @contextmanager
    def get_cursor(self, connection=None, dictionary=True):
        """
        Context manager for database cursors
        Automatically handles cursor creation and cleanup
        """
        cursor = None
        should_close_connection = False
        
        try:
            # If no connection provided, get one
            if connection is None:
                connection = self.connection_pool.get_connection()
                should_close_connection = True
                
                # Verify connection is alive
                if not connection.is_connected():
                    connection.reconnect()
            
            # Create cursor
            cursor = connection.cursor(dictionary=dictionary, buffered=True)
            logger.debug("📝 Database cursor created")
            
            yield cursor
            
        except Error as e:
            logger.error(f"❌ Database cursor error: {e}")
            if connection:
                connection.rollback()
            raise
        finally:
            if cursor:
                cursor.close()
                logger.debug("📝 Database cursor closed")
            
            if should_close_connection and connection and connection.is_connected():
                connection.close()
                logger.debug("🔗 Database connection closed")
    
    def execute_query(self, query: str, params: Optional[Tuple] = None, 
                     fetch: bool = True, commit: bool = False) -> Optional[List[Dict[str, Any]]]:
        """
        Execute a single query safely
        Args:
            query: SQL query string
            params: Query parameters
            fetch: Whether to fetch results
            commit: Whether to commit transaction
        Returns:
            Query results if fetch=True, None otherwise
        """
        try:
            with self.get_connection() as connection:
                with self.get_cursor(connection) as cursor:
                    logger.debug(f"🔍 Executing query: {query[:100]}...")
                    
                    # Execute query
                    cursor.execute(query, params)
                    
                    # Commit if requested
                    if commit:
                        connection.commit()
                        logger.debug("💾 Transaction committed")
                    
                    # Fetch results if requested
                    if fetch:
                        results = cursor.fetchall()
                        logger.debug(f"📊 Query returned {len(results)} rows")
                        return results
                    
                    return None
                    
        except Error as e:
            logger.error(f"❌ Query execution error: {e}")
            raise
    
    def execute_many(self, query: str, params_list: List[Tuple], commit: bool = True) -> int:
        """
        Execute a query multiple times with different parameters
        Args:
            query: SQL query string
            params_list: List of parameter tuples
            commit: Whether to commit transaction
        Returns:
            Number of affected rows
        """
        try:
            with self.get_connection() as connection:
                with self.get_cursor(connection) as cursor:
                    logger.debug(f"🔍 Executing batch query: {query[:100]}...")
                    
                    # Execute many
                    cursor.executemany(query, params_list)
                    
                    # Commit if requested
                    if commit:
                        connection.commit()
                        logger.debug("💾 Batch transaction committed")
                    
                    affected_rows = cursor.rowcount
                    logger.debug(f"📊 Batch query affected {affected_rows} rows")
                    return affected_rows
                    
        except Error as e:
            logger.error(f"❌ Batch query execution error: {e}")
            raise
    
    def get_last_insert_id(self) -> Optional[int]:
        """Get the last inserted ID from the current connection"""
        try:
            with self.get_connection() as connection:
                with self.get_cursor(connection) as cursor:
                    cursor.execute("SELECT LAST_INSERT_ID()")
                    result = cursor.fetchone()
                    return result['LAST_INSERT_ID()'] if result else None
        except Error as e:
            logger.error(f"❌ Error getting last insert ID: {e}")
            return None
    
    def health_check(self) -> Dict[str, Any]:
        """
        Perform comprehensive database health check
        Returns:
            Dictionary with health status and details
        """
        health_status = {
            'status': 'unhealthy',
            'connection_pool': False,
            'database_accessible': False,
            'tables_exist': False,
            'error': None
        }
        
        try:
            # Test connection pool
            if self.connection_pool:
                health_status['connection_pool'] = True
            
            # Test database connection
            with self.get_connection() as connection:
                health_status['database_accessible'] = True
                
                # Check if required tables exist
                with self.get_cursor(connection) as cursor:
                    cursor.execute("""
                        SELECT COUNT(*) as table_count 
                        FROM information_schema.tables 
                        WHERE table_schema = %s 
                        AND table_name IN ('users', 'crop_data', 'crop_risk_data', 'insurance_claims', 'chat_history', 'prediction_history')
                    """, (os.getenv('MYSQL_DATABASE', 'crop_prediction_db'),))
                    
                    result = cursor.fetchone()
                    if result and result['table_count'] >= 6:
                        health_status['tables_exist'] = True
            
            # Overall status
            if all([health_status['connection_pool'], 
                   health_status['database_accessible'], 
                   health_status['tables_exist']]):
                health_status['status'] = 'healthy'
            
        except Error as e:
            health_status['error'] = str(e)
            logger.error(f"❌ Database health check failed: {e}")
        
        return health_status

# Global database manager instance
db_manager = DatabaseManager()

def get_db_manager() -> DatabaseManager:
    """Get the global database manager instance"""
    return db_manager

# Convenience functions for common operations
def safe_execute_query(query: str, params: Optional[Tuple] = None, 
                      fetch: bool = True, commit: bool = False) -> Optional[List[Dict[str, Any]]]:
    """Convenience function for safe query execution"""
    return db_manager.execute_query(query, params, fetch, commit)

def safe_execute_many(query: str, params_list: List[Tuple], commit: bool = True) -> int:
    """Convenience function for safe batch execution"""
    return db_manager.execute_many(query, params_list, commit)

def test_database_connection() -> bool:
    """Convenience function for connection testing"""
    return db_manager.test_connection()

def get_database_health() -> Dict[str, Any]:
    """Convenience function for health checking"""
    return db_manager.health_check()
